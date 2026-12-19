package fl.code.modules.appointment.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.OffsetDateTime;

/**
 * Reserva de un cliente registrado. No trae nombre ni celular: salen de su cuenta.
 *
 * <pre>{@code
 * POST /api/citas/1/cliente
 * Authorization: Bearer <token de CLIENT>
 * { "barberId": 7, "serviceId": 3, "startAt": "2026-12-20T10:00:00-05:00" }
 * }</pre>
 */
public record CreateClientAppointmentRequest(
      @NotNull @Positive Long barberId,
      @NotNull @Positive Long serviceId,
      @NotNull OffsetDateTime startAt
) {
}