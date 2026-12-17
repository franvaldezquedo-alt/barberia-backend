package fl.code.shared.segurity;

import fl.code.shared.exceptions.BusinessException;
import fl.code.shared.error.ErrorCode;
import jakarta.enterprise.context.RequestScoped;
import org.eclipse.microprofile.jwt.JsonWebToken;

/** Datos del usuario autenticado. Evita que cada resource lea claims por su cuenta. */
@RequestScoped
public class CurrentUser {

  public static final String BARBERSHOP_CLAIM = "barberia_id";

  private final JsonWebToken jwt;

  public CurrentUser(JsonWebToken jwt) {
    this.jwt = jwt;
  }

  public Long id() {
    return Long.valueOf(jwt.getSubject());
  }

  public Long barbershopId() {
    Object claim = jwt.getClaim(BARBERSHOP_CLAIM);
    if (claim == null) {
      throw new BusinessException(ErrorCode.NO_BARBERSHOP_IN_SESSION);
    }
    return Long.valueOf(claim.toString());
  }
}
