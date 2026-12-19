package fl.code.modules.catalog.api;

import fl.code.modules.catalog.application.CatalogQueryService;
import fl.code.shared.web.ApiResponse;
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

/**
 * Endpoints públicos del catálogo de servicios.
 *
 * <p>Solo traduce HTTP a llamadas del caso de uso: no tiene lógica de negocio.
 */
@Path("/api/servicios")
@Produces(MediaType.APPLICATION_JSON)
public class CatalogResource {

  private final CatalogQueryService catalogQueryService;

  public CatalogResource(CatalogQueryService catalogQueryService) {
    this.catalogQueryService = catalogQueryService;
  }

  /**
   * Servicios activos de una barbería. Es público porque el cliente los ve antes de reservar.
   *
   * <pre>{@code GET /api/servicios/1}</pre>
   */
  @GET
  @Path("/{barbershopId}")
  @PermitAll
  public Response findActiveByBarbershopId(@PathParam("barbershopId") @Positive Long barbershopId,
                                           @Context UriInfo uriInfo) {
    return ApiResponse.ok(
          "Servicios activos de la barbería",
          catalogQueryService.findActiveByBarbershopId(barbershopId),
          uriInfo);
  }
}