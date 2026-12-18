package fl.code.modules.services.resource;

import fl.code.modules.services.service.ServicesService;
import fl.code.shared.response.ApiResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/api/servicios")
@Produces(MediaType.APPLICATION_JSON)
public class ServicesResource {

  private final ServicesService service;

  public ServicesResource(ServicesService service) {
    this.service = service;
  }

  @GET
  @Path("/{barbershopId}")
  @PermitAll
  public Response findActiveByBarbershopId(
        @PathParam("barbershopId") @Positive Long barbershopId,
        @Context UriInfo uri) {
    return ApiResponse.ok(
          "Servicios activos de la barbería",
          service.findActiveByBarbershopId(barbershopId),
          uri);
  }
}
