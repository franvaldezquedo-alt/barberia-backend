package fl.code.shared.security;

import fl.code.shared.error.BusinessException;
import fl.code.shared.error.CommonErrorCode;
import jakarta.enterprise.context.RequestScoped;
import jakarta.json.JsonNumber;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.Objects;

/**
 * Datos del usuario autenticado en la petición actual.
 *
 * <p>Centraliza la lectura de claims para que ningún resource ni servicio
 * acceda al JWT directamente. Ejemplo en un resource:
 *
 * <pre>{@code
 * currentUser.requireBarbershop(barbershopId); // 403 si no es su barbería
 * }</pre>
 */
@RequestScoped
public class CurrentUser {

  private final JsonWebToken jwt;

  public CurrentUser(JsonWebToken jwt) {
    this.jwt = jwt;
  }

  /**
   * Id del usuario autenticado (claim {@code sub}).
   *
   * @throws BusinessException {@code UNAUTHORIZED} si la petición no trae token
   */
  public Long userId() {
    String subject = jwt.getSubject();
    if (subject == null) {
      throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
    }
    return Long.valueOf(subject);
  }

  /**
   * Id de la barbería del usuario.
   *
   * @throws BusinessException {@code NO_BARBERSHOP_IN_SESSION} si el token no tiene barbería
   */
  public Long barbershopId() {
    Object claim = jwt.getClaim(JwtClaims.BARBERSHOP_ID);
    if (claim == null) {
      throw new BusinessException(CommonErrorCode.NO_BARBERSHOP_IN_SESSION);
    }
    return toLong(claim);
  }

  /**
   * Indica si el usuario tiene el rol indicado.
   *
   * @param role una constante de {@link Roles}
   */
  public boolean hasRole(String role) {
    return jwt.getGroups() != null && jwt.getGroups().contains(role);
  }

  /**
   * Verifica que el usuario pertenezca a la barbería indicada.
   * Evita que un admin o barbero consulte datos de otra barbería cambiando el id en la URL.
   *
   * @param barbershopId barbería que se intenta acceder
   * @throws BusinessException {@code FORBIDDEN} si no es su barbería
   */
  public void requireBarbershop(Long barbershopId) {
    if (!Objects.equals(barbershopId(), barbershopId)) {
      throw new BusinessException(CommonErrorCode.FORBIDDEN);
    }
  }

  /**
   * Verifica que el usuario autenticado sea el usuario indicado.
   *
   * @param userId usuario que se intenta consultar
   * @throws BusinessException {@code FORBIDDEN} si el id no coincide con el token
   */
  public void requireUser(Long userId) {
    if (!Objects.equals(userId(), userId)) {
      throw new BusinessException(CommonErrorCode.FORBIDDEN);
    }
  }

  /** SmallRye puede devolver el claim como JsonNumber, Number o String según cómo se firmó. */
  private static Long toLong(Object claim) {
    if (claim instanceof JsonNumber jsonNumber) {
      return jsonNumber.longValue();
    }
    if (claim instanceof Number number) {
      return number.longValue();
    }
    return Long.valueOf(claim.toString());
  }
}