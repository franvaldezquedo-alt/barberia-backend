package fl.code.shared.error;

/**
 * Errores transversales que no pertenecen a ningún módulo de negocio:
 * validación, autenticación, autorización y fallos inesperados.
 *
 * <p>Los nombres {@code VALIDATION_ERROR}, {@code UNAUTHORIZED}, {@code FORBIDDEN}
 * e {@code INTERNAL_ERROR} se mantienen iguales a los de la versión anterior
 * para no romper al front.
 */
public enum CommonErrorCode implements ErrorCode {

  VALIDATION_ERROR(400, "Revisa los datos ingresados"),
  MALFORMED_REQUEST(400, "No se pudo procesar la solicitud"),
  UNAUTHORIZED(401, "Debes iniciar sesión"),
  FORBIDDEN(403, "No tienes permiso para esta acción"),
  NO_BARBERSHOP_IN_SESSION(403, "Tu usuario no tiene una barbería asignada"),
  RESOURCE_NOT_FOUND(404, "El recurso solicitado no existe"),
  METHOD_NOT_ALLOWED(405, "Método no permitido para esta ruta"),
  UNSUPPORTED_MEDIA_TYPE(415, "Formato no soportado, envía application/json"),
  INTERNAL_ERROR(500, "Ocurrió un error, intenta nuevamente");

  private final int httpStatus;
  private final String message;

  CommonErrorCode(int httpStatus, String message) {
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