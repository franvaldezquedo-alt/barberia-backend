package fl.code.modules.services.mapper;

import fl.code.modules.services.dtos.ServiceResponse;
import fl.code.modules.services.model.Service;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ServicesMapper {

  public ServiceResponse toResponse(Service service) {
    return new ServiceResponse(
          service.getId(),
          service.getBarbershopId(),
          service.getName(),
          service.getDescription(),
          service.getPrice(),
          service.getDurationMin(),
          service.getImageUrl());
  }
}
