package fl.code.modules.auth.application.impl;

import fl.code.modules.auth.api.dto.request.ChangePasswordRequest;
import fl.code.modules.auth.application.PasswordService;
import fl.code.modules.auth.application.token.RefreshTokenManager;
import fl.code.modules.auth.domain.AuthErrorCode;
import fl.code.modules.users.application.UserLookup;
import fl.code.modules.users.domain.User;
import fl.code.shared.error.BusinessException;
import fl.code.shared.security.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Implementación de {@link PasswordService}.
 *
 * <p>Vive en {@code auth} y no en {@code user} porque necesita revocar sesiones,
 * y así {@code user} no depende de {@code auth}.
 */
@ApplicationScoped
public class DefaultPasswordService implements PasswordService {

  private final UserLookup userLookup;
  private final PasswordHasher passwordHasher;
  private final RefreshTokenManager refreshTokenManager;
  private final Clock clock;

  public DefaultPasswordService(UserLookup userLookup,
                                PasswordHasher passwordHasher,
                                RefreshTokenManager refreshTokenManager,
                                Clock clock) {
    this.userLookup = userLookup;
    this.passwordHasher = passwordHasher;
    this.refreshTokenManager = refreshTokenManager;
    this.clock = clock;
  }

  @Override
  @Transactional
  public void changePassword(Long userId, ChangePasswordRequest request) {
    User user = userLookup.getById(userId);

    if (!passwordHasher.matches(request.currentPassword(), user.getPasswordHash())) {
      throw new BusinessException(AuthErrorCode.WRONG_PASSWORD);
    }
    if (request.newPassword().equals(request.currentPassword())) {
      throw new BusinessException(AuthErrorCode.SAME_PASSWORD);
    }

    user.changePassword(passwordHasher.hash(request.newPassword()), OffsetDateTime.now(clock));

    // Si alguien más conocía la contraseña anterior, pierde su sesión en este momento.
    refreshTokenManager.revokeAll(userId);
  }
}