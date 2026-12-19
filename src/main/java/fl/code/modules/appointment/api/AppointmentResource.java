package fl.code.modules.appointment.api;

import fl.code.modules.appointment.api.dto.request.CreateAppointmentRequest;
import fl.code.modules.appointment.api.dto.request.CreateClientAppointmentRequest;
import fl.code.modules.appointment.application.AppointmentBookingService;
import fl.code.modules.appointment.application.AppointmentQueryService;
import fl.code.modules.appointment.application.AppointmentScope;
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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.time.LocalDate;

/**
 * Endpoints de citas.
 *
 * <p>La autorización se decide aquí, que es donde está el token: se verifica que la barbería sea
 * la del usuario y se arma el {@link AppointmentScope}. Los servicios no leen el JWT.
 */
@Path("/api/citas")
@Produces(MediaType.APPLICATION_JSON)
public class AppointmentResource {

  private final AppointmentBookingService appointmentBookingService;
  private final AppointmentQueryService appointmentQueryService;
  private final CurrentUser currentUser;

  public AppointmentResource(AppointmentBookingService appointmentBookingService,
                             AppointmentQueryService appointmentQueryService,
                             CurrentUser currentUser) {
    this.appointmentBookingService = appointmentBookingService;
    this.appointmentQueryService = appointmentQueryService;
    this.currentUser = currentUser;
  }

  /**
   * Agenda de la barbería. El admin ve todas las citas; el barbero, solo las suyas.
   *
   * <pre>{@code GET /api/citas/1?desde=2026-12-18&hasta=2026-12-24}</pre>
   */
  @GET
  @Path("/{barbershopId}")
  @RolesAllowed({Roles.ADMIN_BARBERSHOP, Roles.BARBER})
  public Response findAgenda(@PathParam("barbershopId") @Positive Long barbershopId,
                             @QueryParam("desde") @NotNull LocalDate from,
                             @QueryParam("hasta") @NotNull LocalDate to,
                             @Context UriInfo uriInfo) {
    currentUser.requireBarbershop(barbershopId);

    AppointmentScope scope = currentUser.hasRole(Roles.BARBER)
          ? AppointmentScope.singleBarber(barbershopId, currentUser.userId())
          : AppointmentScope.wholeBarbershop(barbershopId);

    return ApiResponse.ok(
          "Citas de la barbería",
          appointmentQueryService.findAgenda(scope, from, to),
          uriInfo);
  }

  /** {@code GET /api/citas/clientes/1}: citas del cliente autenticado. */
  @GET
  @Path("/clientes/{clientId}")
  @RolesAllowed(Roles.CLIENT)
  public Response findByClient(@PathParam("clientId") @Positive Long clientId,
                               @Context UriInfo uriInfo) {
    currentUser.requireUser(clientId);

    return ApiResponse.ok(
          "Citas del cliente",
          appointmentQueryService.findByClientId(clientId),
          uriInfo);
  }

  /**
   * Reserva pública de un invitado. La respuesta incluye {@code expiresAt}, la hora límite
   * para pagar el adelanto.
   */
  @POST
  @Path("/{barbershopId}")
  @PermitAll
  @Consumes(MediaType.APPLICATION_JSON)
  public Response bookForGuest(@PathParam("barbershopId") @Positive Long barbershopId,
                               @NotNull @Valid CreateAppointmentRequest request,
                               @Context UriInfo uriInfo) {
    return ApiResponse.created(
          "Cita reservada. Paga el adelanto antes de la hora límite para confirmarla",
          appointmentBookingService.bookForGuest(barbershopId, request),
          uriInfo);
  }

  /**
   * Reserva de un cliente registrado. El cliente se identifica por el token:
   * no puede reservar a nombre de otro.
   *
   * <pre>{@code POST /api/citas/1/cliente}</pre>
   */
  @POST
  @Path("/{barbershopId}/cliente")
  @RolesAllowed(Roles.CLIENT)
  @Consumes(MediaType.APPLICATION_JSON)
  public Response bookForClient(@PathParam("barbershopId") @Positive Long barbershopId,
                                @NotNull @Valid CreateClientAppointmentRequest request,
                                @Context UriInfo uriInfo) {
    return ApiResponse.created(
          "Cita reservada. Paga el adelanto antes de la hora límite para confirmarla",
          appointmentBookingService.bookForClient(barbershopId, currentUser.userId(), request),
          uriInfo);
  }
}