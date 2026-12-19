package fl.code.modules.appointment.application;

import fl.code.modules.appointment.api.dto.response.AppointmentResponse;

import java.time.LocalDate;
import java.util.List;

/** Consulta de la agenda para el personal de la barbería. */
public interface AppointmentQueryService {

  /**
   * Citas que empiezan entre {@code from} y {@code to}, ambos días incluidos,
   * en la zona horaria del negocio.
   *
   * @param scope qué parte de la agenda puede ver quien consulta
   * @throws fl.code.shared.error.BusinessException {@code INVALID_DATE_RANGE} si {@code from > to},
   *         {@code DATE_RANGE_TOO_LARGE} si el rango supera el máximo configurado
   */
  List<AppointmentResponse> findAgenda(AppointmentScope scope, LocalDate from, LocalDate to);

  /** Citas asociadas a un cliente registrado, ordenadas por fecha de inicio. */
  List<AppointmentResponse> findByClientId(Long clientId);
}