package fl.code.modules.auth.application;

import fl.code.modules.auth.api.dto.request.ChangePasswordRequest;

/** Cambio de contraseña del usuario autenticado. */
public interface PasswordService {

  /**
   * Cambia la contraseña y cierra todas las sesiones del usuario.
   *
   * @throws fl.code.shared.error.BusinessException {@code WRONG_PASSWORD} o {@code SAME_PASSWORD}
   */
  void changePassword(Long userId, ChangePasswordRequest request);
}