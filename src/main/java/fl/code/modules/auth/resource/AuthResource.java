package fl.code.modules.auth.resource;

import fl.code.modules.auth.dtos.request.ChangePasswordRequest;
import fl.code.modules.auth.dtos.request.LoginRequest;
import fl.code.modules.auth.dtos.response.TokenResponse;
import fl.code.modules.auth.service.IAuthService;
import fl.code.modules.users.dtos.RegisterClientRequest;
import fl.code.modules.users.service.UserService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.*;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

  private final IAuthService service;
  private final UserService userService;
  private final JsonWebToken jwt;

  public AuthResource(IAuthService service, UserService userService, JsonWebToken jwt) {
    this.service = service;
    this.userService = userService;
    this.jwt = jwt;
  }

  @POST @Path("/login")
  @PermitAll
  public TokenResponse login(@Valid LoginRequest req) {
    return service.login(req);
  }

  @PUT @Path("/users/me/password")
  @Authenticated
  public Response changePassword(@Valid ChangePasswordRequest req) {
    userService.changePassword(Long.valueOf(jwt.getSubject()), req);
    return Response.noContent().build();
  }
  @POST
  @Path("/register")
  @PermitAll
  public Response register(@Valid RegisterClientRequest req) {
    return Response.status(Response.Status.CREATED)
          .entity(service.registerClient(req))
          .build();
  }
}
