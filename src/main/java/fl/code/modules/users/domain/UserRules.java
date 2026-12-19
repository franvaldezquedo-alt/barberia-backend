package fl.code.modules.users.domain;

import fl.code.modules.roles.domain.RoleCode;
import fl.code.shared.error.BusinessException;

/**
 * Reglas de negocio del usuario que dependen de su rol.
 *
 * <p>El formato de los campos (correo, celular, contraseña) se valida en los DTOs.
 * Aquí solo van las reglas que cruzan datos.
 */
public final class UserRules {

  private UserRules() {
  }

  /**
   * ADMIN_BARBERSHOP y BARBER deben tener barbería; ADMINISTRATOR y CLIENT no deben tenerla.
   *
   * <pre>{@code
   * UserRules.requireValidBarbershopAssignment(RoleCode.BARBER, null); // BARBERSHOP_REQUIRED
   * UserRules.requireValidBarbershopAssignment(RoleCode.CLIENT, 5L);   // BARBERSHOP_NOT_ALLOWED
   * }</pre>
   *
   * @throws BusinessException {@code BARBERSHOP_REQUIRED} o {@code BARBERSHOP_NOT_ALLOWED}
   */
  public static void requireValidBarbershopAssignment(RoleCode roleCode, Long barbershopId) {
    boolean hasBarbershop = barbershopId != null;

    if (roleCode.requiresBarbershop() && !hasBarbershop) {
      throw new BusinessException(UserErrorCode.BARBERSHOP_REQUIRED);
    }
    if (!roleCode.requiresBarbershop() && hasBarbershop) {
      throw new BusinessException(UserErrorCode.BARBERSHOP_NOT_ALLOWED);
    }
  }
}