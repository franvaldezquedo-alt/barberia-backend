package fl.code.modules.auth.resource;

import fl.code.modules.auth.dtos.request.LoginRequest;
import fl.code.modules.auth.dtos.request.RefreshRequest;
import fl.code.modules.auth.dtos.response.TokenResponse;
import fl.code.modules.auth.service.IAuthService;
import fl.code.modules.auth.service.impl.AuthService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
public class AuthResource {

  private final IAuthService service;

  public AuthResource(IAuthService service) {
    this.service = service;
  }

  @POST
  @Path("/login")
  public TokenResponse login(@Valid LoginRequest req) {
    return service.login(req);
  }

  @POST
  @Path("/refresh")
  public TokenResponse refresh(@Valid RefreshRequest req) {
    return service.refresh(req.refreshToken());
  }

  @POST
  @Path("/logout")
  public void logout(@Valid RefreshRequest req) {
    service.logout(req.refreshToken());
  }
}
