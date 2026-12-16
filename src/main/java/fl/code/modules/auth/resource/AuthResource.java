package fl.code.modules.auth.resource;

import fl.code.modules.auth.dtos.request.LoginRequest;
import fl.code.modules.auth.service.IAuthService;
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
public class AuthResource {

  private final IAuthService service;

  public AuthResource(IAuthService service) {
    this.service = service;
  }

  @POST
  @Path("/login")
  @Produces(MediaType.TEXT_PLAIN)
  @PermitAll
  public String login(@Valid LoginRequest req) {
    return service.login(req).accessToken();
  }
}
