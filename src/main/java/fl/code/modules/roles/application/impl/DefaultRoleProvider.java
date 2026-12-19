package fl.code.modules.roles.application.impl;

import fl.code.modules.roles.application.RoleProvider;
import fl.code.modules.roles.domain.Role;
import fl.code.modules.roles.domain.RoleCode;
import fl.code.modules.roles.domain.RoleErrorCode;
import fl.code.modules.roles.infrastructure.RoleRepository;
import fl.code.shared.error.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Implementación de {@link RoleProvider} que consulta la base de datos en cada llamada.
 *
 * <p>No abre transacción: es una lectura simple y se ejecuta dentro de la transacción
 * de quien la llama (por ejemplo, la creación de un usuario).
 */
@ApplicationScoped
public class DefaultRoleProvider implements RoleProvider {

  private final RoleRepository roleRepository;

  public DefaultRoleProvider(RoleRepository roleRepository) {
    this.roleRepository = roleRepository;
  }

  @Override
  public Role getActiveRole(RoleCode roleCode) {
    Role role = roleRepository.findByCode(roleCode)
          .orElseThrow(() -> new BusinessException(RoleErrorCode.ROLE_NOT_CONFIGURED));

    if (!role.isActive()) {
      throw new BusinessException(RoleErrorCode.ROLE_INACTIVE);
    }
    return role;
  }
}