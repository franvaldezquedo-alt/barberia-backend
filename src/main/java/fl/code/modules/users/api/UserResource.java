package fl.code.modules.users.api;

import fl.code.modules.users.api.dto.request.CreateAdminBarbershopRequest;
import fl.code.modules.users.api.dto.request.CreateBarberRequest;
import fl.code.modules.users.api.dto.request.RegisterClientRequest;
import fl.code.modules.users.application.ClientRegistrationService;
import fl.code.modules.users.application.StaffService;
import fl.code.shared.security.CurrentUser;
import fl.code.shared.security.Roles;
import fl.code.shared.web.ApiResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * Endpoints de usuarios.
 *
 * <p>Cada método declara su seguridad de forma explícita. Los bodies llevan {@code @NotNull}
 * además de {@code @Valid}, porque {@code @Valid} deja pasar un body vacío ({@code null}).
 */
@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

  private final ClientRegistrationService clientRegistrationService;
  private final StaffService staffService;
  private final CurrentUser currentUser;

  public UserResource(ClientRegistrationService clientRegistrationService,
                      StaffService staffService,
                      CurrentUser currentUser) {
    this.clientRegistrationService = clientRegistrationService;
    this.staffService = staffService;
    this.currentUser = currentUser;
  }

  /** Autoregistro de clientes. Público. */
  @POST
  @Path("/register")
  @PermitAll
  public Response register(@NotNull @Valid RegisterClientRequest request, @Context UriInfo uriInfo) {
    return ApiResponse.created(
          "Usuario registrado correctamente",
          clientRegistrationService.register(request),
          uriInfo);
  }

  /** Barberos activos de una barbería. Público, porque el cliente lo necesita para reservar. */
  @GET
  @Path("/barbers/{barbershopId}")
  @PermitAll
  public Response findActiveBarbers(@PathParam("barbershopId") @Positive Long barbershopId,
                                    @Context UriInfo uriInfo) {
    return ApiResponse.ok(
          "Barberos activos de la barbería",
          staffService.findActiveBarbers(barbershopId),
          uriInfo);
  }

  /** Alta manual de un admin de barbería. Solo para el administrador de la plataforma. */
  @POST
  @Path("/admin-barbershop")
  @RolesAllowed(Roles.ADMINISTRATOR)
  public Response createBarbershopAdmin(@NotNull @Valid CreateAdminBarbershopRequest request,
                                        @Context UriInfo uriInfo) {
    return ApiResponse.created(
          "Administrador de barbería creado correctamente",
          staffService.createBarbershopAdmin(request.toNewStaffMember(), request.barbershopId()),
          uriInfo);
  }

  /** Alta de un barbero en la barbería del admin autenticado. */
  @POST
  @Path("/barbers")
  @RolesAllowed(Roles.ADMIN_BARBERSHOP)
  public Response createBarber(@NotNull @Valid CreateBarberRequest request, @Context UriInfo uriInfo) {
    return ApiResponse.created(
          "Barbero creado correctamente",
          staffService.createBarber(request.toNewStaffMember(), currentUser.barbershopId()),
          uriInfo);
  }
}