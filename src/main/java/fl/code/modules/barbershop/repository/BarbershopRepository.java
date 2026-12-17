package fl.code.modules.barbershop.repository;

import fl.code.modules.barbershop.model.Barbershop;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BarbershopRepository implements PanacheRepositoryBase<Barbershop, Long> {

  public boolean existsBySlug(String slug) {
    return count("slug", slug) > 0;
  }

  public boolean existsBySlugAndIdNot(String slug, Long id) {
    return count("slug = ?1 and id <> ?2", slug, id) > 0;
  }
}