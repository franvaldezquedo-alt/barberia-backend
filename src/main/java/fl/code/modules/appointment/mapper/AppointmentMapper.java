package fl.code.modules.appointment.mapper;

import fl.code.modules.appointment.model.Appointment;
import fl.code.modules.appointment.dtos.AppointmentResponse;
import fl.code.modules.appointment.dtos.AppointmentResponse.BarberResponse;
import fl.code.modules.appointment.dtos.AppointmentResponse.ClientResponse;
import fl.code.modules.appointment.dtos.AppointmentResponse.ServiceResponse;
import fl.code.modules.appointment.model.AppointmentServiceItem;
import fl.code.modules.users.model.User;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AppointmentMapper {

  public AppointmentResponse toResponse(Appointment appointment,
                                        AppointmentServiceItem appointmentService,
                                        String paymentOperation) {
    User client = appointment.getClient();
    ServiceResponse service = appointmentService == null
          ? null
          : new ServiceResponse(
                appointmentService.getService().getId(),
                appointmentService.getService().getName(),
                appointmentService.getPriceApplied(),
                appointmentService.getDurationApplied());

    return new AppointmentResponse(
          appointment.getId(),
          appointment.getCode(),
          appointment.getBarbershopId(),
          appointment.getStatus().getCode(),
          toBarber(appointment.getBarber()),
          client == null
                ? new ClientResponse(null, appointment.getGuestName(), appointment.getGuestPhone())
                : toClient(client),
          service,
          appointment.getStartAt(),
          appointment.getEndAt(),
          appointment.getAdvancementPay(),
          appointment.getExpiresAt(),
          paymentOperation);
  }

  private static BarberResponse toBarber(User barber) {
    return new BarberResponse(barber.getId(), barber.getName());
  }

  private static ClientResponse toClient(User client) {
    return new ClientResponse(client.getId(), client.getName(), client.getPhone());
  }
}
