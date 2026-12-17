package fl.code.shared.error;

/** Catálogo único de errores de negocio. El front decide por name(), no por el mensaje. */
public enum ErrorCode {
  INVALID_CREDENTIALS(401, "Usuario o contraseña incorrectos"),
  SESSION_EXPIRED(401, "Tu sesión expiró, vuelve a ingresar"),
  WRONG_PASSWORD(400, "La contraseña actual no es correcta"),
  SAME_PASSWORD(400, "La nueva contraseña debe ser distinta"),

  USER_ALREADY_EXISTS(409, "Teléfono o correo ya registrado"),
  USER_NOT_FOUND(404, "Usuario no encontrado"),
  ROLE_INACTIVE(400, "El rol está inactivo"),

  BARBERSHOP_NOT_FOUND(404, "Barbería no encontrada"),
  BARBERSHOP_REQUIRED(400, "Este tipo de usuario necesita una barbería"),
  BARBERSHOP_NOT_ALLOWED(400, "Este tipo de usuario no debe tener una barbería"),
  NO_BARBERSHOP_IN_SESSION(403, "Tu usuario no tiene una barbería asignada");

  private final int status;
  private final String message;

  ErrorCode(int status, String message) {
    this.status = status;
    this.message = message;
  }

  public int status() { return status; }
  public String message() { return message; }
}
