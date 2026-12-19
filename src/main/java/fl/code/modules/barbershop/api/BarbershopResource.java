package fl.code.modules.barbershop.api;

import fl.code.modules.barbershop.api.dto.request.CreateBarbershopRequest;
import fl.code.modules.barbershop.application.BarbershopQueryService;
import fl.code.modules.barbershop.application.BarbershopRegistrationService;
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
 * Endpoints de barberías. Las consultas son públicas; el alta es solo para ADMINISTRATOR.
 *
 * <p>Cada método declara su seguridad. Antes había un {@code @RolesAllowed} a nivel de clase
 * con excepciones {@code @PermitAll}, y era fácil olvidar que un método nuevo heredaba la restricción.
 */
@Path("/api/barberias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BarbershopResource {

  private final BarbershopRegistrationService barbershopRegistrationService;
  private final BarbershopQueryService barbershopQueryService;

  public BarbershopResource(BarbershopRegistrationService barbershopRegistrationService,
                            BarbershopQueryService barbershopQueryService) {
    this.barbershopRegistrationService = barbershopRegistrationService;
    this.barbershopQueryService = barbershopQueryService;
  }

  /** {@code GET /api/barberias}: barberías activas. */
  @GET
  @PermitAll
  public Response findActive(@Context UriInfo uriInfo) {
    return ApiResponse.ok("Barberías activas", barbershopQueryService.findActive(), uriInfo);
  }

  /** {@code GET /api/barberias/1}: una barbería activa. */
  @GET
  @Path("/{barbershopId}")
  @PermitAll
  public Response getActiveById(@PathParam("barbershopId") @Positive Long barbershopId,
                                @Context UriInfo uriInfo) {
    return ApiResponse.ok("Barbería encontrada", barbershopQueryService.getActiveById(barbershopId), uriInfo);
  }

  /** {@code POST /api/barberias}: registra una barbería con su dueño. */
  @POST
  @RolesAllowed(Roles.ADMINISTRATOR)
  public Response register(@NotNull @Valid CreateBarbershopRequest request, @Context UriInfo uriInfo) {
    return ApiResponse.created(
          "Barbería creada correctamente",
          barbershopRegistrationService.register(request),
          uriInfo);
  }
}