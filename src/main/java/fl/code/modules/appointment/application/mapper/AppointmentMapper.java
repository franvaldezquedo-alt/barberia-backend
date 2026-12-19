package fl.code.modules.appointment.application.mapper;

import fl.code.modules.appointment.api.dto.response.AppointmentResponse;
import fl.code.modules.appointment.api.dto.response.AppointmentResponse.BarberSummary;
import fl.code.modules.appointment.api.dto.response.AppointmentResponse.ClientSummary;
import fl.code.modules.appointment.api.dto.response.AppointmentResponse.ServiceSummary;
import fl.code.modules.appointment.domain.Appointment;
import fl.code.modules.appointment.domain.AppointmentServiceItem;
import fl.code.modules.users.domain.User;
import jakarta.enterprise.context.ApplicationScoped;

/** Convierte citas a DTOs de la API. No contiene reglas de negocio. */
@ApplicationScoped
public class AppointmentMapper {

  /**
   * @param appointment     cita con barbero, cliente y estado ya cargados
   * @param serviceItem     servicio reservado, o {@code null} si no se encontró
   * @param operationNumber número de operación Yape, o {@code null} si aún no paga
   */
  public AppointmentResponse toResponse(Appointment appointment,
                                        AppointmentServiceItem serviceItem,
                                        String operationNumber) {
    return new AppointmentResponse(
          appointment.getId(),
          appointment.getCode(),
          appointment.getBarbershopId(),
          appointment.getStatus().getCode(),
          toBarber(appointment.getBarber()),
          toClient(appointment),
          toService(serviceItem),
          appointment.getStartAt(),
          appointment.getEndAt(),
          appointment.getAdvancePayment(),
          appointment.getExpiresAt(),
          operationNumber);
  }

  private static BarberSummary toBarber(User barber) {
    return new BarberSummary(barber.getId(), barber.getName());
  }

  /** Cliente registrado si lo hay; si no, los datos del invitado (sin id). */
  private static ClientSummary toClient(Appointment appointment) {
    User client = appointment.getClient();
    return client == null
          ? new ClientSummary(null, appointment.getGuestName(), appointment.getGuestPhone())
          : new ClientSummary(client.getId(), client.getName(), client.getPhone());
  }

  private static ServiceSummary toService(AppointmentServiceItem serviceItem) {
    if (serviceItem == null) {
      return null;
    }
    return new ServiceSummary(
          serviceItem.getService().getId(),
          serviceItem.getService().getName(),
          serviceItem.getPriceApplied(),
          serviceItem.getDurationApplied());
  }
}