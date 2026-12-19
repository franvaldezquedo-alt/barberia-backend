package fl.code.modules.auth.domain;

import fl.code.shared.error.ErrorCode;

/** Errores propios del módulo de autenticación. */
public enum AuthErrorCode implements ErrorCode {

  /**
   * Mismo error si el correo no existe, la contraseña es incorrecta o el usuario está inactivo,
   * para no revelar cuál de las tres falló.
   */
  INVALID_CREDENTIALS(401, "Usuario o contraseña incorrectos"),

  /** Refresh token inexistente, vencido, revocado o reutilizado. El front debe pedir login de nuevo. */
  SESSION_EXPIRED(401, "Tu sesión expiró, vuelve a ingresar"),

  WRONG_PASSWORD(400, "La contraseña actual no es correcta"),
  SAME_PASSWORD(400, "La nueva contraseña debe ser distinta");

  private final int httpStatus;
  private final String message;

  AuthErrorCode(int httpStatus, String message) {
    this.httpStatus = httpStatus;
    this.message = message;
  }

  @Override
  public int httpStatus() {
    return httpStatus;
  }

  @Override
  public String message() {
    return message;
  }
}