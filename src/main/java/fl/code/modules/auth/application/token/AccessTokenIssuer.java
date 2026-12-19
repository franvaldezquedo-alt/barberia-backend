package fl.code.modules.auth.application.token;

import fl.code.modules.users.domain.User;

/**
 * Emite access tokens de corta duración.
 *
 * <p>Los servicios dependen de esta interfaz y no de SmallRye JWT. En un test se puede
 * reemplazar por una implementación que devuelva un token fijo.
 */
public interface AccessTokenIssuer {

  /** Firma un token con la identidad, el rol y la barbería del usuario. */
  IssuedAccessToken issue(User user);
}