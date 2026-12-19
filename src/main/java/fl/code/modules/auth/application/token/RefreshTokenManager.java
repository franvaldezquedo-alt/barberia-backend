package fl.code.modules.auth.application.token;

/**
 * Ciclo de vida de los refresh tokens.
 *
 * <p>No abre transacciones: las define quien lo llama. Esto importa porque, al detectar
 * un token reutilizado, la revocación debe guardarse aunque luego se lance un error.
 */
public interface RefreshTokenManager {

  /**
   * Emite el primer token de una sesión nueva (nueva familia).
   *
   * @return token en texto plano; solo se guarda su hash
   */
  String issue(Long userId);

  /**
   * Cambia el token por uno nuevo de la misma familia. Cada token sirve una sola vez.
   *
   * @throws fl.code.shared.error.BusinessException {@code SESSION_EXPIRED} si el token no existe,
   *         venció o ya fue usado. Si ya fue usado, revoca antes toda la familia.
   */
  RefreshTokenRotation rotate(String rawToken);

  /** Cierra la sesión a la que pertenece el token. Si el token no existe, no hace nada. */
  void revokeSession(String rawToken);

  /** Cierra todas las sesiones del usuario en todos sus dispositivos. */
  void revokeAll(Long userId);
}