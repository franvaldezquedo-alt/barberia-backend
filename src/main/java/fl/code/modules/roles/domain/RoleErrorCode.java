package fl.code.modules.roles.domain;

import fl.code.shared.error.ErrorCode;

/** Errores propios del módulo de roles. */
public enum RoleErrorCode implements ErrorCode {

  /**
   * El rol existe pero está desactivado. Es un estado del sistema, no un error en los datos
   * enviados, por eso se responde 409 y no 400.
   */
  ROLE_INACTIVE(409, "Este tipo de usuario no está habilitado por ahora"),

  /**
   * El rol no existe en la tabla {@code role}. Es un error de configuración (faltó el script
   * de datos iniciales): responde 500 y queda registrado en el log.
   */
  ROLE_NOT_CONFIGURED(500, "Ocurrió un error, intenta nuevamente");

  private final int httpStatus;
  private final String message;

  RoleErrorCode(int httpStatus, String message) {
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