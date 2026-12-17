package fl.code.modules.users.resource;

import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.users.dtos.CreateAdminBarbershopRequest;
import fl.code.modules.users.dtos.CreateBarberRequest;
import fl.code.modules.users.dtos.RegisterClientRequest;
import fl.code.modules.users.service.impl.ClientRegistrationService;
import fl.code.modules.users.service.impl.StaffService;
import fl.code.shared.segurity.CurrentUser;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

  private final ClientRegistrationService clients;
  private final StaffService staff;
  private final CurrentUser currentUser;

  public UserResource(ClientRegistrationService clients, StaffService staff, CurrentUser currentUser) {
    this.clients = clients;
    this.staff = staff;
    this.currentUser = currentUser;
  }

  @POST
  @Path("/register")
  @PermitAll
  public Response register(@Valid RegisterClientRequest req) {
    return created(clients.register(req));
  }

  @POST
  @Path("/admin-barbershop")
  @RolesAllowed("ADMINISTRATOR")
  public Response createAdmin(@Valid CreateAdminBarbershopRequest req) {
    return created(staff.createAdmin(req));
  }

  @POST
  @Path("/barbers")
  @RolesAllowed("ADMIN_BARBERSHOP")
  public Response createBarber(@Valid CreateBarberRequest req) {
    return created(staff.createBarber(req, currentUser.barbershopId()));
  }

  private static Response created(UserResponse user) {
    return Response.status(Response.Status.CREATED).entity(user).build();
  }
}
