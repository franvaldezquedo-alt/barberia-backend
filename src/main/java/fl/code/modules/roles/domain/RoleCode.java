package fl.code.modules.roles.domain;

import fl.code.shared.security.Roles;

/**
 * Roles que el sistema conoce en tiempo de compilación, con sus reglas de negocio.
 *
 * <p>El texto de cada rol se toma de {@link Roles}, así existe una sola fuente de verdad
 * para el código que va en la base de datos, en el JWT y en {@code @RolesAllowed}.
 *
 * <pre>{@code
 * RoleCode.BARBER.code();               // "BARBER"
 * RoleCode.BARBER.requiresBarbershop(); // true
 * }</pre>
 */
public enum RoleCode {

  /** Administrador de la plataforma. Crea barberías; no pertenece a ninguna. */
  ADMINISTRATOR(Roles.ADMINISTRATOR, false),

  /** Dueño o encargado de una barbería. Gestiona barberos, servicios y citas de su local. */
  ADMIN_BARBERSHOP(Roles.ADMIN_BARBERSHOP, true),

  /** Barbero de una barbería. Ve y atiende citas. */
  BARBER(Roles.BARBER, true),

  /** Cliente final. Reserva citas en cualquier barbería. */
  CLIENT(Roles.CLIENT, false);

  private final String code;
  private final boolean requiresBarbershop;

  RoleCode(String code, boolean requiresBarbershop) {
    this.code = code;
    this.requiresBarbershop = requiresBarbershop;
  }

  /** Valor guardado en {@code role.code_role}. */
  public String code() {
    return code;
  }

  /**
   * Indica si el usuario con este rol debe tener una barbería asignada.
   * {@code true} para ADMIN_BARBERSHOP y BARBER; {@code false} para el resto,
   * que además no deben tener una.
   */
  public boolean requiresBarbershop() {
    return requiresBarbershop;
  }
}