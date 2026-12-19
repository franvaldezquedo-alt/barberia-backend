package fl.code.modules.auth.application.impl;

import fl.code.modules.auth.api.dto.request.LoginRequest;
import fl.code.modules.auth.api.dto.response.TokenResponse;
import fl.code.modules.auth.application.AuthService;
import fl.code.modules.auth.application.token.AccessTokenIssuer;
import fl.code.modules.auth.application.token.IssuedAccessToken;
import fl.code.modules.auth.application.token.RefreshTokenManager;
import fl.code.modules.auth.application.token.RefreshTokenRotation;
import fl.code.modules.auth.domain.AuthErrorCode;
import fl.code.modules.users.application.UserLookup;
import fl.code.modules.users.domain.User;
import fl.code.shared.error.BusinessException;
import fl.code.shared.security.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;

/** Implementación de {@link AuthService}. */
@ApplicationScoped
public class DefaultAuthService implements AuthService {

  private final UserLookup userLookup;
  private final PasswordHasher passwordHasher;
  private final AccessTokenIssuer accessTokenIssuer;
  private final RefreshTokenManager refreshTokenManager;
  private final Clock clock;

  /**
   * Hash de relleno para comparar cuando el correo no existe. Así el login tarda lo mismo
   * exista o no el usuario, y no se puede averiguar qué correos están registrados.
   * Se calcula una sola vez, al crear el bean.
   */
  private final String timingSafeDummyHash;

  public DefaultAuthService(UserLookup userLookup,
                            PasswordHasher passwordHasher,
                            AccessTokenIssuer accessTokenIssuer,
                            RefreshTokenManager refreshTokenManager,
                            Clock clock) {
    this.userLookup = userLookup;
    this.passwordHasher = passwordHasher;
    this.accessTokenIssuer = accessTokenIssuer;
    this.refreshTokenManager = refreshTokenManager;
    this.clock = clock;
    this.timingSafeDummyHash = passwordHasher.hash("timing-safe-dummy-password");
  }

  @Override
  @Transactional
  public TokenResponse login(LoginRequest request) {
    Optional<User> candidate = userLookup.findByMail(request.mail());

    // BCrypt se ejecuta siempre, exista o no el usuario: el tiempo de respuesta no revela nada.
    String hashToCompare = candidate.map(User::getPasswordHash).orElse(timingSafeDummyHash);
    boolean passwordMatches = passwordHasher.matches(request.password(), hashToCompare);

    User user = candidate
          .filter(found -> passwordMatches)
          .filter(User::isActive)
          .orElseThrow(() -> new BusinessException(AuthErrorCode.INVALID_CREDENTIALS));

    user.registerAccess(OffsetDateTime.now(clock));
    return buildTokenResponse(user, refreshTokenManager.issue(user.getId()));
  }

  /**
   * {@code dontRollbackOn}: si se detecta un token reutilizado, la revocación de la familia
   * debe guardarse aunque se responda con error.
   */
  @Override
  @Transactional(dontRollbackOn = BusinessException.class)
  public TokenResponse refresh(String refreshToken) {
    RefreshTokenRotation rotation = refreshTokenManager.rotate(refreshToken);

    Optional<User> activeUser = userLookup.findActiveById(rotation.userId());
    if (activeUser.isEmpty()) {
      // Usuario desactivado o eliminado: se cierran todas sus sesiones, incluido el token recién rotado.
      refreshTokenManager.revokeAll(rotation.userId());
      throw new BusinessException(AuthErrorCode.SESSION_EXPIRED);
    }
    return buildTokenResponse(activeUser.get(), rotation.newRefreshToken());
  }

  @Override
  @Transactional
  public void logout(String refreshToken) {
    refreshTokenManager.revokeSession(refreshToken);
  }

  private TokenResponse buildTokenResponse(User user, String refreshToken) {
    IssuedAccessToken accessToken = accessTokenIssuer.issue(user);
    return new TokenResponse(accessToken.token(), refreshToken, accessToken.expiresInSeconds());
  }
}