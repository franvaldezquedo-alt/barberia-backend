package fl.code.modules.auth.segurity;

import fl.code.modules.users.model.User;
import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import java.time.Duration;
import java.util.Set;


@ApplicationScoped
public class TokenService {

  @ConfigProperty(name = "app.jwt.issuer")
  String issuer;

  @ConfigProperty(name = "app.jwt.duration-minutes")
  long durationMinutes;

  public String generate(User user) {
    JwtClaimsBuilder builder = Jwt.issuer(issuer)
          .subject(String.valueOf(user.getId()))
          .upn(user.getMail())
          .groups(Set.of(user.getRole().getCode()))
          .claim("name", user.getName())
          .expiresIn(Duration.ofMinutes(durationMinutes));

    if (user.getBarberId() != null) {
      builder.claim("barberia_id", user.getBarberId());
    }

    return builder.sign();
  }

  public long expiresInSeconds() {
    return durationMinutes * 60;
  }
}