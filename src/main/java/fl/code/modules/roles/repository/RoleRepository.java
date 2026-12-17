package fl.code.modules.roles.repository;

import fl.code.modules.roles.model.Role;
import fl.code.modules.roles.model.RoleCode;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class RoleRepository implements PanacheRepositoryBase<Role, Short> {

  public Optional<Role> findByCode(RoleCode code) {
    return find("code", code.name()).firstResultOptional();
  }
}
