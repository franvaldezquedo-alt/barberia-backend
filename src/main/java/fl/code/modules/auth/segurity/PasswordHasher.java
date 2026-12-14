package fl.code.modules.auth.segurity;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PasswordHasher {
  private static final int COST = 12;

  public String hash(String raw) {
    return BCrypt.withDefaults().hashToString(COST, raw.toCharArray());
  }

  public boolean matches(String raw, String hash) {
    return BCrypt.verifyer().verify(raw.toCharArray(), hash).verified;
  }
}