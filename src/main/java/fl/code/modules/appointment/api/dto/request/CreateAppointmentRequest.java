package fl.code.modules.appointment.api.dto.request;

import fl.code.shared.validation.CellPhone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

/**
 * Reserva de un invitado.
 *
 * <p>No usa {@code @Future}: que la fecha sea futura se valida en el servicio con el
 * {@code Clock} inyectado, así la regla se puede probar con una hora fija.
 *
 * <pre>{@code
 * POST /api/citas/1
 * {
 *   "barberId": 7,
 *   "serviceId": 3,
 *   "startAt": "2026-12-20T10:00:00-05:00",
 *   "guestName": "Carlos",
 *   "guestPhone": "987654321"
 * }
 * }</pre>
 *
 * @param barberId   barbero elegido
 * @param serviceId  servicio elegido
 * @param startAt    inicio con zona horaria
 * @param guestName  nombre de contacto
 * @param guestPhone celular de contacto
 */
public record CreateAppointmentRequest(
      @NotNull @Positive Long barberId,
      @NotNull @Positive Long serviceId,
      @NotNull OffsetDateTime startAt,
      @NotBlank @Size(max = 100) String guestName,
      @CellPhone String guestPhone
) {
}