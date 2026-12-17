package fl.code.modules.roles.service;

import fl.code.modules.roles.model.Role;
import fl.code.modules.roles.model.RoleCode;
import fl.code.modules.roles.repository.RoleRepository;
import fl.code.shared.exceptions.BusinessException;
import fl.code.shared.error.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RoleProvider {

  private final RoleRepository repo;

  public RoleProvider(RoleRepository repo) {
    this.repo = repo;
  }

  public Role getActive(RoleCode code) {
    // Que falte el rol es un error de configuración (500 + log), no del usuario.
    Role role = repo.findByCode(code)
          .orElseThrow(() -> new IllegalStateException("No existe el rol en la tabla role: " + code));
    if (!role.isActive()) {
      throw new BusinessException(ErrorCode.ROLE_INACTIVE);
    }
    return role;
  }
}
