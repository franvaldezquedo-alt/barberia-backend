package fl.code.modules.users.domain;

import java.util.Locale;

/**
 * Forma única de guardar y buscar correos.
 *
 * <p>Al guardar y al buscar se aplica la misma regla. Así {@code " Fran@Mail.com "}
 * y {@code "fran@mail.com"} son el mismo usuario.
 */
public final class EmailNormalizer {

  private EmailNormalizer() {
  }

  /**
   * Quita espacios y pasa a minúsculas.
   *
   * <p>{@link Locale#ROOT} evita sorpresas con idiomas como el turco, donde
   * {@code "I".toLowerCase()} no da {@code "i"}.
   *
   * @param mail correo tal como llegó
   * @return correo normalizado, o {@code null} si llegó {@code null}
   */
  public static String normalize(String mail) {
    return mail == null ? null : mail.trim().toLowerCase(Locale.ROOT);
  }
}