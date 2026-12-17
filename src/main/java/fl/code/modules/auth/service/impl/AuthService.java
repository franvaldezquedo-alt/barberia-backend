package fl.code.modules.auth.service.impl;

import fl.code.modules.auth.dtos.request.LoginRequest;
import fl.code.modules.auth.dtos.response.TokenResponse;
import fl.code.modules.auth.segurity.TokenService;
import fl.code.modules.auth.service.IAuthService;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.User;
import fl.code.modules.users.repository.UserRepository;
import fl.code.shared.exceptions.BusinessException;
import fl.code.shared.error.ErrorCode;
import fl.code.shared.segurity.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;

/** Abrir, renovar y cerrar sesión. */
@ApplicationScoped
public class AuthService implements IAuthService {

  private final UserRepository users;
  private final PasswordHasher hasher;
  private final TokenService tokens;
  private final RefreshTokenService refreshTokens;

  public AuthService(UserRepository users, PasswordHasher hasher,
                     TokenService tokens, RefreshTokenService refreshTokens) {
    this.users = users;
    this.hasher = hasher;
    this.tokens = tokens;
    this.refreshTokens = refreshTokens;
  }

  @Transactional
  public TokenResponse login(LoginRequest req) {
    // Mismo error si falla el correo, la contraseña o el usuario está inactivo.
    User user = users.findByMail(NewUser.normalizeMail(req.mail()))
          .filter(User::isActive)
          .filter(u -> hasher.matches(req.password(), u.getPasswordHash()))
          .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

    user.registerAccess(OffsetDateTime.now());
    return toResponse(user, refreshTokens.issue(user.getId()));
  }

  /** dontRollbackOn: si se detecta un token reutilizado, la revocación debe quedar guardada. */
  @Transactional(dontRollbackOn = BusinessException.class)
  public TokenResponse refresh(String refreshToken) {
    RefreshTokenService.Rotation rotation = refreshTokens.rotate(refreshToken);
    User user = users.findByIdOptional(rotation.userId())
          .filter(User::isActive)
          .orElseThrow(() -> new BusinessException(ErrorCode.SESSION_EXPIRED));
    return toResponse(user, rotation.refreshToken());
  }

  @Transactional
  public void logout(String refreshToken) {
    refreshTokens.revokeSession(refreshToken);
  }

  private TokenResponse toResponse(User user, String refreshToken) {
    return new TokenResponse(tokens.generate(user), refreshToken, tokens.expiresInSeconds());
  }
}
