package fl.code.modules.appointment.domain;

import fl.code.shared.error.ErrorCode;

/** Errores propios del módulo de citas. */
public enum AppointmentErrorCode implements ErrorCode {

  APPOINTMENT_START_IN_PAST(400, "La fecha de inicio debe ser futura"),
  APPOINTMENT_SLOT_UNAVAILABLE(409, "El horario seleccionado ya no está disponible"),

  /** Evita que alguien bloquee la agenda con reservas que no piensa pagar. */
  TOO_MANY_PENDING_APPOINTMENTS(409, "Tienes reservas pendientes de pago. Paga o espera a que venzan"),

  INVALID_DATE_RANGE(400, "La fecha inicial no puede ser posterior a la fecha final"),
  DATE_RANGE_TOO_LARGE(400, "El rango de fechas es demasiado amplio"),

  /** Falta el estado en {@code appointment_status}: error de configuración, se registra en el log. */
  APPOINTMENT_STATUS_NOT_CONFIGURED(500, "Ocurrió un error, intenta nuevamente");

  private final int httpStatus;
  private final String message;

  AppointmentErrorCode(int httpStatus, String message) {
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