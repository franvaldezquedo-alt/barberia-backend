package fl.code.modules.appointment.application;

import fl.code.modules.appointment.api.dto.request.CreateAppointmentRequest;
import fl.code.modules.appointment.api.dto.request.CreateClientAppointmentRequest;
import fl.code.modules.appointment.api.dto.response.AppointmentResponse;

/** Reserva de citas. */
public interface AppointmentBookingService {

  /**
   * Reserva una cita pendiente de pago para un invitado.
   *
   * @param barbershopId barbería donde se reserva
   * @param request      barbero, servicio, hora de inicio y datos del invitado
   * @return la cita creada, con el adelanto y la hora en que vence
   * @throws fl.code.shared.error.BusinessException si la hora ya pasó, el celular tiene demasiadas
   *         reservas pendientes, la barbería, el barbero o el servicio no están disponibles,
   *         o el horario se cruza con otra cita
   */
  AppointmentResponse bookForGuest(Long barbershopId, CreateAppointmentRequest request);

  /**
   * Reserva una cita pendiente de pago para un cliente registrado.
   *
   * @param clientId id del cliente autenticado (sale del token)
   * @param request      barbero, servicio, hora de inicio y datos del cliente
   * @throws fl.code.shared.error.BusinessException los mismos errores que
   *         {@link #bookForGuest}, más {@code USER_NOT_FOUND} si el cliente fue desactivado
   */
  AppointmentResponse bookForClient(Long barbershopId, Long clientId, CreateClientAppointmentRequest request);
}