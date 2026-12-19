package fl.code.modules.catalog.application.impl;

import fl.code.modules.catalog.api.dto.ServiceOfferingResponse;
import fl.code.modules.catalog.application.CatalogQueryService;
import fl.code.modules.catalog.application.ServiceOfferingProvider;
import fl.code.modules.catalog.application.mapper.ServiceOfferingMapper;
import fl.code.modules.catalog.domain.CatalogErrorCode;
import fl.code.modules.catalog.domain.ServiceOffering;
import fl.code.modules.catalog.infrastructure.ServiceOfferingRepository;
import fl.code.shared.error.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

/**
 * Implementa las dos interfaces del catálogo.
 *
 * <p>Una sola clase porque ambas leen el mismo repositorio y son pequeñas. Los clientes
 * siguen separados: la API solo ve {@link CatalogQueryService} y {@code appointment} solo ve
 * {@link ServiceOfferingProvider} (segregación de interfaces). Si alguna crece, se separa
 * en su propia clase sin tocar a quienes las usan.
 *
 * <p>Son lecturas: no abren transacción propia. Cuando se llaman desde una reserva,
 * se ejecutan dentro de la transacción de la reserva.
 */
@ApplicationScoped
public class DefaultCatalogService implements CatalogQueryService, ServiceOfferingProvider {

  private final ServiceOfferingRepository serviceOfferingRepository;
  private final ServiceOfferingMapper serviceOfferingMapper;

  public DefaultCatalogService(ServiceOfferingRepository serviceOfferingRepository,
                               ServiceOfferingMapper serviceOfferingMapper) {
    this.serviceOfferingRepository = serviceOfferingRepository;
    this.serviceOfferingMapper = serviceOfferingMapper;
  }

  @Override
  public List<ServiceOfferingResponse> findActiveByBarbershopId(Long barbershopId) {
    return serviceOfferingRepository.findActiveByBarbershopId(barbershopId).stream()
          .map(serviceOfferingMapper::toResponse)
          .toList();
  }

  @Override
  public ServiceOffering getBookableService(Long serviceId, Long barbershopId) {
    return serviceOfferingRepository.findActiveByIdAndBarbershopId(serviceId, barbershopId)
          .orElseThrow(() -> new BusinessException(CatalogErrorCode.SERVICE_NOT_FOUND));
  }
}