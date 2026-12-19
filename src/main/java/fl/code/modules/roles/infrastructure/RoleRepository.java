package fl.code.modules.roles.infrastructure;

import fl.code.modules.roles.domain.Role;
import fl.code.modules.roles.domain.RoleCode;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

/**
 * Acceso a la tabla {@code role}.
 *
 */
@ApplicationScoped
public class RoleRepository implements PanacheRepositoryBase<Role, Short> {

  /**
   * Busca un rol por su código, esté activo o no.
   *
   * @param roleCode rol buscado
   * @return el rol, o vacío si no está registrado en la base de datos
   */
  public Optional<Role> findByCode(RoleCode roleCode) {
    return find("code", roleCode.code()).firstResultOptional();
  }
}