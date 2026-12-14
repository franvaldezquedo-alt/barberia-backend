package fl.code.modules.users.model;

import java.util.Set;

public final class Role {
  public static final String ADMIN_PLATAFORMA = "ADMIN_PLATAFORMA";
  public static final String ADMIN_BARBERIA = "ADMIN_BARBERIA";
  public static final String BARBERO = "BARBERO";
  public static final String CLIENTE = "CLIENTE";

  public static final Set<String> ALL = Set.of(ADMIN_PLATAFORMA, ADMIN_BARBERIA, BARBERO, CLIENTE);
  public static final Set<String> CON_BARBERIA = Set.of(ADMIN_BARBERIA, BARBERO);

  private Role() {}
}