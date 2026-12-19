package fl.code.modules.appointment.domain;

/**
 * Quien hace la reserva.
 *
 * <p>Es {@code sealed}: solo existen {@link Guest} y {@link RegisteredClient}. Cualquier
 * {@code switch} sobre un {@code Booker} debe cubrir ambos casos, o no compila.
 */
public sealed interface Booker permits Guest, RegisteredClient {

  /** Celular de contacto. Se usa para el límite de reservas pendientes. */
  String contactPhone();
}