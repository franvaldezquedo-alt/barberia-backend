package fl.code.modules.auth.mapper;

import fl.code.modules.auth.dtos.response.TokenResponse;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AuthMapper {

  public TokenResponse toTokenResponse(String jwt) {
    return TokenResponse.builder()
          .accessToken(jwt)
          .build();
  }
}