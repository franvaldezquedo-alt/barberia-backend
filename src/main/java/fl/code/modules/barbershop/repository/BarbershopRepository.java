package fl.code.modules.barbershop.repository;

import fl.code.modules.barbershop.model.Barbershop;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class BarbershopRepository implements PanacheRepositoryBase<Barbershop, Long> {

  public List<Barbershop> findActive() {
    return list("active", true);
  }

  public Optional<Barbershop> findActiveById(Long id) {
    return find("id = ?1 and active = true", id).firstResultOptional();
  }

}