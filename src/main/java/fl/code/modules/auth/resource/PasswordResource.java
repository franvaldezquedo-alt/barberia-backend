package fl.code.modules.auth.resource;

import fl.code.modules.auth.dtos.request.ChangePasswordRequest;
import fl.code.modules.auth.service.IPasswordService;
import fl.code.shared.segurity.CurrentUser;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** Vive en auth para que users no dependa de auth. La URL no cambia. */
@Path("/api/users/me/password")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class PasswordResource {

  private final IPasswordService service;
  private final CurrentUser currentUser;

  public PasswordResource(IPasswordService service, CurrentUser currentUser) {
    this.service = service;
    this.currentUser = currentUser;
  }

  @PUT
  public void change(@Valid ChangePasswordRequest req) {
    service.change(currentUser.id(), req);
  }
}
