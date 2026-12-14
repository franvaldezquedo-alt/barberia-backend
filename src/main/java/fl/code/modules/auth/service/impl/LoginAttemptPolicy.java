package fl.code.modules.auth.service.impl;

import fl.code.modules.users.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.OffsetDateTime;

@ApplicationScoped
public class LoginAttemptPolicy {

  @ConfigProperty(name = "app.auth.max-failed-attempts")
  int maxAttempts;

  @ConfigProperty(name = "app.auth.block-minutes")
  int blockMinutes;

  public boolean estaBloqueado(User user, OffsetDateTime now) {
    return user.getBlockedUntil() != null && user.getBlockedUntil().isAfter(now);
  }

  public void registrarFallo(User user, OffsetDateTime now) {
    short intentos = (short) (nz(user.getFailedAttempts()) + 1);
    if (intentos >= maxAttempts) {
      user.setBlockedUntil(now.plusMinutes(blockMinutes));
      intentos = 0;
    }
    user.setFailedAttempts(intentos);
    user.setUpdatedAt(now);
  }

  public void registrarExito(User user, OffsetDateTime now) {
    user.setFailedAttempts((short) 0);
    user.setBlockedUntil(null);
    user.setLastAccess(now);
  }

  private static short nz(Short s) {
    return s == null ? 0 : s;
  }
}