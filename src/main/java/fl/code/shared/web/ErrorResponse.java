package fl.code.shared.web;

import fl.code.shared.error.ErrorCode;

import java.time.Instant;
import java.util.List;

/**
 * Cuerpo único para todas las respuestas de error de la API.
 *
 * @param status    código HTTP
 * @param message   mensaje para el usuario final
 * @param error     código estable y detalle por campo
 * @param timestamp momento del error (UTC)
 * @param path      ruta solicitada, sin query string
 */
public record ErrorResponse(int status, String message, ErrorBody error, Instant timestamp, String path) {

  /**
   * @param code    nombre del {@link ErrorCode}; el front decide por este valor
   * @param details errores por campo; lista vacía si no aplica
   */
  public record ErrorBody(String code, List<FieldError> details) {
  }

  /**
   * @param field   nombre del campo inválido
   * @param message motivo
   */
  public record FieldError(String field, String message) {
  }

  /** Construye la respuesta a partir de un {@link ErrorCode}. */
  public static ErrorResponse of(ErrorCode errorCode, List<FieldError> details, String path) {
    return new ErrorResponse(
          errorCode.httpStatus(),
          errorCode.message(),
          new ErrorBody(errorCode.name(), List.copyOf(details)),
          Instant.now(),
          path);
  }
}