package fl.code.modules.appointment.api.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Cita tal como la ve el personal de la barbería o el cliente que reservó.
 *
 * <p>Los nombres de los campos del JSON son los mismos de la versión anterior.
 *
 * @param id               identificador interno
 * @param code             código público, por ejemplo {@code APT-7KQ2M9XD}
 * @param barbershopId     barbería
 * @param status           código del estado, por ejemplo {@code PENDING_PAYMENT}
 * @param barber           barbero asignado
 * @param client           cliente registrado o invitado
 * @param service          servicio con el precio y la duración aplicados
 * @param startAt          inicio
 * @param endAt            fin
 * @param advancementPay   adelanto en soles
 * @param expiresAt        hora límite para pagar el adelanto
 * @param paymentOperation número de operación Yape, o {@code null}
 */
public record AppointmentResponse(
      Long id,
      String code,
      Long barbershopId,
      String status,
      BarberSummary barber,
      ClientSummary client,
      ServiceSummary service,
      OffsetDateTime startAt,
      OffsetDateTime endAt,
      BigDecimal advancementPay,
      OffsetDateTime expiresAt,
      String paymentOperation
) {

  /** @param id barbero; @param name nombre visible */
  public record BarberSummary(Long id, String name) {
  }

  /** {@code id} es {@code null} cuando reservó un invitado. */
  public record ClientSummary(Long id, String name, String phone) {
  }

  /** Precio y duración tal como se aplicaron al reservar. */
  public record ServiceSummary(Long id, String name, BigDecimal price, Integer durationMin) {
  }
}