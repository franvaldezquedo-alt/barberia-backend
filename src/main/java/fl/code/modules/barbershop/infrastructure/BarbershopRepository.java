package fl.code.modules.barbershop.infrastructure;

import fl.code.modules.barbershop.domain.Barbershop;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla {@code barbershop}.
 *
 * <p>Es interno del módulo: otros módulos deben usar
 * {@link fl.code.modules.barbershop.application.BarbershopProvider}.
 */
@ApplicationScoped
public class BarbershopRepository implements PanacheRepositoryBase<Barbershop, Long> {

  /** Barberías activas ordenadas por nombre, para el listado público. */
  public List<Barbershop> findActive() {
    return list("active = true", Sort.by("name"));
  }

  public Optional<Barbershop> findActiveById(Long barbershopId) {
    return find("id = ?1 and active = true", barbershopId).firstResultOptional();
  }
}