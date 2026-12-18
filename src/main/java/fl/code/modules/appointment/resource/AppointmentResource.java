package fl.code.modules.appointment.resource;

import fl.code.modules.appointment.service.AppointmentService;
import fl.code.modules.appointment.dtos.CreateAppointmentRequest;
import fl.code.shared.response.ApiResponse;
import fl.code.shared.segurity.CurrentUser;
import io.quarkus.security.ForbiddenException;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.annotation.security.RolesAllowed;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Path("/api/citas")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADMIN_BARBERSHOP", "BARBER"})
public class AppointmentResource {

  private final AppointmentService service;
  private final CurrentUser currentUser;

  public AppointmentResource(AppointmentService service, CurrentUser currentUser) {
    this.service = service;
    this.currentUser = currentUser;
  }

  @GET
  @Path("/{barbershopId}")
  public Response findByBarbershopId(
        @PathParam("barbershopId") @Positive Long barbershopId,
        @QueryParam("desde") @NotNull LocalDate from,
        @QueryParam("hasta") @NotNull LocalDate to,
        @Context UriInfo uri) {
    if (!currentUser.barbershopId().equals(barbershopId)) {
      throw new ForbiddenException();
    }
    return ApiResponse.ok("Citas de la barbería",
          service.findByBarbershopIdAndDateRange(barbershopId, from, to), uri);
  }

  @POST
  @Path("/{barbershopId}")
  @PermitAll
  @Consumes(MediaType.APPLICATION_JSON)
  public Response create(@PathParam("barbershopId") @Positive Long barbershopId,
                         @Valid CreateAppointmentRequest request,
                         @Context UriInfo uri) {
    return ApiResponse.created(
          "Cita creada. Tienes 30 minutos para pagar el adelanto",
          service.create(barbershopId, request),
          uri);
  }
}
