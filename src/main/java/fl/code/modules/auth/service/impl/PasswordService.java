package fl.code.modules.auth.service.impl;

import fl.code.modules.auth.dtos.request.ChangePasswordRequest;
import fl.code.modules.auth.service.IPasswordService;
import fl.code.modules.users.model.User;
import fl.code.modules.users.repository.UserRepository;
import fl.code.shared.exceptions.BusinessException;
import fl.code.shared.error.ErrorCode;
import fl.code.shared.segurity.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;

@ApplicationScoped
public class PasswordService implements IPasswordService {

  private final UserRepository users;
  private final PasswordHasher hasher;
  private final RefreshTokenService refreshTokens;

  public PasswordService(UserRepository users, PasswordHasher hasher, RefreshTokenService refreshTokens) {
    this.users = users;
    this.hasher = hasher;
    this.refreshTokens = refreshTokens;
  }

  @Transactional
  public void change(Long userId, ChangePasswordRequest req) {
    User user = users.findByIdOptional(userId)
          .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

    if (!hasher.matches(req.currentPassword(), user.getPasswordHash())) {
      throw new BusinessException(ErrorCode.WRONG_PASSWORD);
    }
    if (req.newPassword().equals(req.currentPassword())) {
      throw new BusinessException(ErrorCode.SAME_PASSWORD);
    }

    user.changePassword(hasher.hash(req.newPassword()), OffsetDateTime.now());
    refreshTokens.revokeAll(userId);   // cierra la sesión en todos los dispositivos
  }
}
