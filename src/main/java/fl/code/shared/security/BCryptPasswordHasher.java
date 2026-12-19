package fl.code.shared.security;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Implementación de {@link PasswordHasher} con BCrypt.
 *
 * <p>El costo se configura con {@code app.security.bcrypt-cost} (12 por defecto).
 * En tests puedes bajarlo a 4 para que corran más rápido.
 *
 * <p>BCrypt solo considera los primeros 72 bytes. Por eso los DTOs limitan la contraseña
 * a 72 caracteres: con tildes o ñ un carácter ocupa 2 bytes, así que el límite real es menor.
 */
@ApplicationScoped
public class BCryptPasswordHasher implements PasswordHasher {

  private final int cost;

  public BCryptPasswordHasher(
        @ConfigProperty(name = "app.security.bcrypt-cost", defaultValue = "12") int cost) {
    this.cost = cost;
  }

  @Override
  public String hash(String rawPassword) {
    return BCrypt.withDefaults().hashToString(cost, rawPassword.toCharArray());
  }

  @Override
  public boolean matches(String rawPassword, String passwordHash) {
    return BCrypt.verifyer().verify(rawPassword.toCharArray(), passwordHash).verified;
  }
}