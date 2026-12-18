package fl.code.modules.services.service;

import fl.code.modules.services.dtos.ServiceResponse;
import fl.code.modules.services.mapper.ServicesMapper;
import fl.code.modules.services.repository.ServicesRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class ServicesService {

  private final ServicesRepository repository;
  private final ServicesMapper mapper;

  public ServicesService(ServicesRepository repository, ServicesMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  public List<ServiceResponse> findActiveByBarbershopId(Long barbershopId) {
    return repository.findActiveByBarbershopId(barbershopId).stream()
          .map(mapper::toResponse)
          .toList();
  }
}
