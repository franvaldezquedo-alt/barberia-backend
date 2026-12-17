package fl.code.modules.roles.model;

/** Debe coincidir con role.code_role en la base de datos. */
public enum RoleCode {
  ADMINISTRATOR(false),
  ADMIN_BARBERSHOP(true),
  BARBER(true),
  CLIENT(false);

  private final boolean requiresBarbershop;

  RoleCode(boolean requiresBarbershop) {
    this.requiresBarbershop = requiresBarbershop;
  }

  public boolean requiresBarbershop() { return requiresBarbershop; }
}
