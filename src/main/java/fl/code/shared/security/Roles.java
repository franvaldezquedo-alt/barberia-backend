package fl.code.shared.security;

/**
 * Nombres de los roles tal como viajan en el claim {@code groups} del JWT.
 *
 * <p>Son constantes {@code String} porque {@code @RolesAllowed} solo acepta constantes
 * de compilación. Deben coincidir con {@code role.code_role} en la base de datos
 * y con el enum {@code RoleCode} del módulo {@code role}.
 *
 * <pre>{@code
 * @RolesAllowed({Roles.ADMIN_BARBERSHOP, Roles.BARBER})
 * }</pre>
 */
public final class Roles {

  public static final String ADMINISTRATOR = "ADMINISTRATOR";
  public static final String ADMIN_BARBERSHOP = "ADMIN_BARBERSHOP";
  public static final String BARBER = "BARBER";
  public static final String CLIENT = "CLIENT";

  private Roles() {
  }
}