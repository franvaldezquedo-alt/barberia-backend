package fl.code.modules.catalog.application.mapper;

import fl.code.modules.catalog.api.dto.ServiceOfferingResponse;
import fl.code.modules.catalog.domain.ServiceOffering;
import jakarta.enterprise.context.ApplicationScoped;

/** Convierte entidades del catálogo a DTOs de la API. No contiene reglas de negocio. */
@ApplicationScoped
public class ServiceOfferingMapper {

  public ServiceOfferingResponse toResponse(ServiceOffering serviceOffering) {
    return new ServiceOfferingResponse(
          serviceOffering.getId(),
          serviceOffering.getBarbershopId(),
          serviceOffering.getName(),
          serviceOffering.getDescription(),
          serviceOffering.getPrice(),
          serviceOffering.getDurationMinutes(),
          serviceOffering.getImageUrl());
  }
}