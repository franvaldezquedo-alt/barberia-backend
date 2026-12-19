package fl.code.modules.barbershop.application.impl;

import fl.code.modules.barbershop.api.dto.response.BarbershopResponse;
import fl.code.modules.barbershop.application.BarbershopProvider;
import fl.code.modules.barbershop.application.BarbershopQueryService;
import fl.code.modules.barbershop.application.mapper.BarbershopMapper;
import fl.code.modules.barbershop.domain.Barbershop;
import fl.code.modules.barbershop.domain.BarbershopErrorCode;
import fl.code.modules.barbershop.infrastructure.BarbershopRepository;
import fl.code.shared.error.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Lecturas de barberías: consultas públicas y acceso para otros módulos.
 *
 * <p>La API solo ve {@link BarbershopQueryService} y {@code appointment} solo ve
 * {@link BarbershopProvider} (segregación de interfaces). Son lecturas,
 * así que se ejecutan dentro de la transacción de quien las llama, si la hay.
 */
@ApplicationScoped
public class DefaultBarbershopQueryService implements BarbershopQueryService, BarbershopProvider {

  private final BarbershopRepository barbershopRepository;
  private final BarbershopMapper barbershopMapper;

  public DefaultBarbershopQueryService(BarbershopRepository barbershopRepository,
                                       BarbershopMapper barbershopMapper) {
    this.barbershopRepository = barbershopRepository;
    this.barbershopMapper = barbershopMapper;
  }

  @Override
  public List<BarbershopResponse> findActive() {
    return barbershopRepository.findActive().stream()
          .map(barbershopMapper::toResponse)
          .toList();
  }

  @Override
  public BarbershopResponse getActiveById(Long barbershopId) {
    return barbershopRepository.findActiveById(barbershopId)
          .map(barbershopMapper::toResponse)
          .orElseThrow(() -> new BusinessException(BarbershopErrorCode.BARBERSHOP_NOT_FOUND));
  }

  @Override
  public Barbershop getBookableBarbershop(Long barbershopId) {
    Barbershop barbershop = barbershopRepository.findByIdOptional(barbershopId)
          .orElseThrow(() -> new BusinessException(BarbershopErrorCode.BARBERSHOP_NOT_FOUND));

    if (!barbershop.acceptsBookings()) {
      throw new BusinessException(BarbershopErrorCode.BARBERSHOP_INACTIVE);
    }
    return barbershop;
  }
}