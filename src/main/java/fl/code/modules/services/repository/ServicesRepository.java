package fl.code.modules.services.repository;

import fl.code.modules.services.model.Service;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ServicesRepository implements PanacheRepositoryBase<Service, Long> {

  public List<Service> findActiveByBarbershopId(Long barbershopId) {
    return list("barbershopId = ?1 and active = true order by name", barbershopId);
  }

  public Optional<Service> findActiveByIdAndBarbershopId(Long serviceId, Long barbershopId) {
    return find("id = ?1 and barbershopId = ?2 and active = true", serviceId, barbershopId)
          .firstResultOptional();
  }
}
