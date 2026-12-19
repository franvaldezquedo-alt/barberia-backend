package fl.code.modules.barbershop.application;

import fl.code.modules.barbershop.api.dto.response.BarbershopResponse;

import java.util.List;

/** Consultas públicas de barberías. */
public interface BarbershopQueryService {

  /** Barberías activas ordenadas por nombre; lista vacía si no hay. */
  List<BarbershopResponse> findActive();

  /**
   * Una barbería activa.
   *
   * @throws fl.code.shared.error.BusinessException {@code BARBERSHOP_NOT_FOUND} si no existe
   *         o está inactiva (al público no se le distingue un caso del otro)
   */
  BarbershopResponse getActiveById(Long barbershopId);
}