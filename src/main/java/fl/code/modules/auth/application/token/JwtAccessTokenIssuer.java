package fl.code.modules.auth.application.token;

import fl.code.modules.users.domain.User;
import fl.code.shared.security.JwtClaims;
import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.build.JwtClaimsBuilder;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Duration;
import java.util.Set;

/**
 * Implementación de {@link AccessTokenIssuer} con SmallRye JWT.
 *
 * <p>Claims del token:
 * <ul>
 *   <li>{@code sub}: id del usuario</li>
 *   <li>{@code upn}: correo</li>
 *   <li>{@code groups}: rol, lo lee {@code @RolesAllowed}</li>
 *   <li>{@code name}: nombre visible</li>
 *   <li>{@code barberia_id}: solo si el usuario pertenece a una barbería</li>
 * </ul>
 *
 * <p>La clave de firma se toma de {@code smallrye.jwt.sign.key.location}.
 */
@ApplicationScoped
public class JwtAccessTokenIssuer implements AccessTokenIssuer {

  private final String issuer;
  private final Duration validity;

  public JwtAccessTokenIssuer(@ConfigProperty(name = "app.jwt.issuer") String issuer,
                              @ConfigProperty(name = "app.jwt.duration-minutes") long durationMinutes) {
    this.issuer = issuer;
    this.validity = Duration.ofMinutes(durationMinutes);
  }

  @Override
  public IssuedAccessToken issue(User user) {
    JwtClaimsBuilder claims = Jwt.issuer(issuer)
          .subject(String.valueOf(user.getId()))
          .upn(user.getMail())
          .groups(Set.of(user.roleCode()))
          .claim(JwtClaims.FULL_NAME, user.getName())
          .expiresIn(validity);

    if (user.getBarbershopId() != null) {
      claims.claim(JwtClaims.BARBERSHOP_ID, user.getBarbershopId());
    }
    return new IssuedAccessToken(claims.sign(), validity.toSeconds());
  }
}