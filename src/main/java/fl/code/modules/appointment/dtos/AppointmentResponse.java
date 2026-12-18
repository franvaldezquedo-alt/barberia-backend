package fl.code.modules.appointment.dtos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record AppointmentResponse(
      Long id,
      String code,
      Long barbershopId,
      String status,
      BarberResponse barber,
      ClientResponse client,
      ServiceResponse service,
      OffsetDateTime startAt,
      OffsetDateTime endAt,
      BigDecimal advancementPay,
      OffsetDateTime expiresAt,
      String paymentOperation
) {

  public record BarberResponse(Long id, String name) {}

  public record ClientResponse(Long id, String name, String phone) {}

  public record ServiceResponse(Long id, String name, BigDecimal price, Integer durationMin) {}
}
