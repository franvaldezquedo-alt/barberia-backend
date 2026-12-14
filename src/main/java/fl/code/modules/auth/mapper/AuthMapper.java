package fl.code.modules.auth.mapper;

import fl.code.modules.auth.dtos.response.SessionUserResponse;
import fl.code.modules.auth.dtos.response.TokenResponse;
import fl.code.modules.users.model.User;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AuthMapper {

  private static final String BEARER = "Bearer";

  public TokenResponse toTokenResponse(User user, String jwt, long expiresInSeconds) {
    return new TokenResponse(jwt, BEARER, expiresInSeconds, toSessionUser(user));
  }

  public SessionUserResponse toSessionUser(User u) {
    return new SessionUserResponse(u.getId(), u.getUser(), u.getName(), u.getRole(), u.getBarberId());
  }
}