package fl.code.modules.appointment.domain;

/**
 * Estados de cita que el código necesita conocer por nombre.
 *
 * <p>Debe coincidir con {@code appointment_status.code_status}. Solo se listan los estados
 * que la lógica usa directamente; los demás existen en la tabla y se leen desde ahí.
 */
public enum AppointmentStatusCode {

  /** Recién reservada, esperando el adelanto. Bloquea el horario hasta {@code expiresAt}. */
  PENDING_PAYMENT;

  /** Valor guardado en {@code appointment_status.code_status}. */
  public String code() {
    return name();
  }
}