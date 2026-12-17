package fl.code.modules.auth.segurity;

import fl.code.modules.users.model.User;
import fl.code.shared.segurity.CurrentUser;
import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.util.Set;

/** Genera el access token (JWT de corta duración). */
@ApplicationScoped
public class TokenService {

  private final String issuer;
  private final long durationMinutes;

  public TokenService(@ConfigProperty(name = "app.jwt.issuer") String issuer,
                      @ConfigProperty(name = "app.jwt.duration-minutes") long durationMinutes) {
    this.issuer = issuer;
    this.durationMinutes = durationMinutes;
  }

  public String generate(User user) {
    JwtClaimsBuilder builder = Jwt.issuer(issuer)
          .subject(String.valueOf(user.getId()))
          .upn(user.getMail())
          .groups(Set.of(user.getRole().getCode()))
          .claim("name", user.getName())
          .expiresIn(Duration.ofMinutes(durationMinutes));
    if (user.getBarbershopId() != null) {
      builder.claim(CurrentUser.BARBERSHOP_CLAIM, user.getBarbershopId());
    }
    return builder.sign();
  }

  public long expiresInSeconds() {
    return durationMinutes * 60;
  }
}
