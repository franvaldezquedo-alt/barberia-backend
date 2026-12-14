package fl.code.modules.users.resource;

import fl.code.modules.auth.dtos.request.CreateUserRequest;
import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.users.service.UserService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

  private final UserService service;

  public UserResource(UserService service) {
    this.service = service;
  }

  @POST
  @PermitAll
  public Response create(@QueryParam("barberiaId") Long barberiaId,
                         @Valid CreateUserRequest req) {
    UserResponse created = service.createUser(req, barberiaId);
    return Response.status(Response.Status.CREATED).entity(created).build();
  }


}