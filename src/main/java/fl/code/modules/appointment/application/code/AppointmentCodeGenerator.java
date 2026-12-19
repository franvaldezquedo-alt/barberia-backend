package fl.code.modules.appointment.application.code;

/**
 * Genera el código público de una cita.
 *
 * <p>Es una interfaz para poder fijar el código en los tests o cambiar el formato
 * sin tocar el servicio de reservas.
 */
public interface AppointmentCodeGenerator {

  /** Código nuevo, por ejemplo {@code APT-7KQ2M9XD}. */
  String nextCode();
}