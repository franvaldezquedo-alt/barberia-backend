package fl.code.modules.roles.application;

import fl.code.modules.roles.domain.Role;
import fl.code.modules.roles.domain.RoleCode;

/**
 * Punto de entrada público del módulo de roles.
 */
public interface RoleProvider {

  /**
   * Obtiene un rol listo para asignarse a un usuario.
   *
   * @param roleCode rol requerido
   * @return el rol activo
   * @throws fl.code.shared.error.BusinessException
   *         {@code ROLE_NOT_CONFIGURED} si no existe en la base de datos,
   *         {@code ROLE_INACTIVE} si existe pero está desactivado
   */
  Role getActiveRole(RoleCode roleCode);
}