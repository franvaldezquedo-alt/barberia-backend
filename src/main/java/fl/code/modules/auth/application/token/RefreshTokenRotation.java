package fl.code.modules.auth.application.token;

/**
 * Resultado de cambiar un refresh token usado por uno nuevo.
 *
 * @param userId          dueño de la sesión
 * @param newRefreshToken token nuevo en texto plano, para devolverlo al cliente
 */
public record RefreshTokenRotation(Long userId, String newRefreshToken) {

  /** Oculta el token para que nunca termine en un log. */
  @Override
  public String toString() {
    return "RefreshTokenRotation[userId=%d, newRefreshToken=***]".formatted(userId);
  }
}