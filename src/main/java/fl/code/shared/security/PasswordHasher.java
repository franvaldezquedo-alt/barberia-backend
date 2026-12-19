package fl.code.shared.security;

/**
 * Abstracción para el hash de contraseñas.
 *
 * <p>Los servicios dependen de esta interfaz y no de BCrypt (inversión de dependencias).
 * Si mañana cambias a Argon2, solo agregas otra implementación.
 */
public interface PasswordHasher {

  /**
   * Genera el hash de una contraseña en texto plano.
   *
   * @param rawPassword contraseña ingresada por el usuario
   * @return hash listo para guardar en base de datos
   */
  String hash(String rawPassword);

  /**
   * Compara una contraseña en texto plano con un hash guardado.
   *
   * @param rawPassword  contraseña ingresada por el usuario
   * @param passwordHash hash guardado en base de datos
   * @return {@code true} si coinciden
   */
  boolean matches(String rawPassword, String passwordHash);
}