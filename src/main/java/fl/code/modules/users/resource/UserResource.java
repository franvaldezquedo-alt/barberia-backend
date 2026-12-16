package fl.code.modules.users.resource;

import fl.code.modules.auth.dtos.request.ChangePasswordRequest;
import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.users.dtos.CreateAdminBarbershopRequest;
import fl.code.modules.users.dtos.CreateBarberRequest;
import fl.code.modules.users.dtos.RegisterClientRequest;
import fl.code.modules.users.service.IUserService;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

  private final IUserService service;
  private final JsonWebToken jwt;

  public UserResource(IUserService service, JsonWebToken jwt) {
    this.service = service;
    this.jwt = jwt;
  }

  @POST
  @Path("/register")
  @PermitAll
  public Response register(@Valid RegisterClientRequest req) {
    UserResponse created = service.registerClient(req);
    return Response.status(Response.Status.CREATED)
          .entity(created)
          .build();
  }

  @POST
  @Path("/admin-barbershop")
  @RolesAllowed("ADMINISTRATOR")
  public Response createAdminBarbershop(@Valid CreateAdminBarbershopRequest req) {
    UserResponse created = service.createAdminBarber(req);
    return Response.status(Response.Status.CREATED).entity(created).build();
  }

  @POST
  @Path("/barbers")
  @RolesAllowed("ADMIN_BARBERSHOP")
  public Response createBarber(@Valid CreateBarberRequest req) {
    UserResponse created = service.createBarber(req, barberiaIdFromToken());
    return Response.status(Response.Status.CREATED).entity(created).build();
  }

  @PUT
  @Path("/me/password")
  @Authenticated
  public Response changePassword(@Valid ChangePasswordRequest req) {
    service.changePassword(Long.valueOf(jwt.getSubject()), req);
    return Response.noContent().build();
  }

  private Long barberiaIdFromToken() {
    Object claim = jwt.getClaim("barberia_id");
    if (claim == null) {
      throw new ForbiddenException("El token no contiene barberia_id");
    }
    try {
      return Long.valueOf(claim.toString());
    } catch (NumberFormatException e) {
      throw new ForbiddenException("El token contiene un barberia_id inválido");
    }
  }
}