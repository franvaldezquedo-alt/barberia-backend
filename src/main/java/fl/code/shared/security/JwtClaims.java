package fl.code.shared.security;

/**
 * Nombres de los claims propios que agrega el sistema al access token.
 *
 * <p>Los usa {@code auth} al emitir el token y {@link CurrentUser} al leerlo,
 * así el nombre del claim vive en un solo lugar.
 */
public final class JwtClaims {

  /** Id de la barbería a la que pertenece el usuario. Solo para ADMIN_BARBERSHOP y BARBER. */
  public static final String BARBERSHOP_ID = "barberia_id";

  /** Nombre visible del usuario. */
  public static final String FULL_NAME = "name";

  private JwtClaims() {
  }
}