package fl.code.modules.auth.application;

import fl.code.modules.auth.api.dto.request.LoginRequest;
import fl.code.modules.auth.api.dto.response.TokenResponse;

/** Abrir, renovar y cerrar sesión. */
public interface AuthService {

  /**
   * Valida credenciales y abre una sesión nueva.
   *
   * @throws fl.code.shared.error.BusinessException {@code INVALID_CREDENTIALS}
   */
  TokenResponse login(LoginRequest request);

  /**
   * Cambia un refresh token por un access token nuevo y otro refresh token.
   *
   * @throws fl.code.shared.error.BusinessException {@code SESSION_EXPIRED}
   */
  TokenResponse refresh(String refreshToken);

  /** Cierra la sesión del refresh token. Es idempotente: cerrar dos veces no falla. */
  void logout(String refreshToken);
}