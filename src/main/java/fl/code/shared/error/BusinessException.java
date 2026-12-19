package fl.code.shared.error;

import java.util.Objects;

/**
 * Excepción para reglas de negocio incumplidas.
 *
 * <p>Se lanza desde la capa {@code application} o {@code domain} y la convierte en
 * respuesta HTTP el {@code GlobalExceptionMapper}. Ninguna otra capa debe construir
 * respuestas de error a mano.
 *
 * <pre>{@code
 * throw new BusinessException(AppointmentErrorCode.APPOINTMENT_SLOT_UNAVAILABLE);
 * }</pre>
 */
public class BusinessException extends RuntimeException {

  private final transient ErrorCode errorCode;

  /**
   * @param errorCode error de negocio; su mensaje se usa como mensaje de la excepción
   */
  public BusinessException(ErrorCode errorCode) {
    super(Objects.requireNonNull(errorCode, "errorCode").message());
    this.errorCode = errorCode;
  }

  /**
   * Úsalo cuando el error de negocio nace de una excepción técnica
   * (por ejemplo, una restricción única de la base de datos) y quieres conservar la causa en los logs.
   *
   * @param errorCode error de negocio
   * @param cause     excepción original
   */
  public BusinessException(ErrorCode errorCode, Throwable cause) {
    super(Objects.requireNonNull(errorCode, "errorCode").message(), cause);
    this.errorCode = errorCode;
  }

  /** Error de negocio que originó la excepción. */
  public ErrorCode errorCode() {
    return errorCode;
  }
}