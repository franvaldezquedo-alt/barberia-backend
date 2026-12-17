package fl.code.modules.barbershop.resourse;

import fl.code.modules.barbershop.dtos.request.CreateBarbershopRequest;
import fl.code.modules.barbershop.service.BarbershopService;
import fl.code.shared.response.ApiResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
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

@Path("/api/barberias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADMINISTRATOR")
public class BarbershopResource {

  private final BarbershopService service;

  public BarbershopResource(BarbershopService service) {
    this.service = service;
  }

  @GET
  @PermitAll
  public Response findActive(@Context UriInfo uri) {
    return ApiResponse.ok("Barberías activas", service.findActive(), uri);
  }

  @GET
  @Path("/{id}")
  @PermitAll
  public Response findActiveById(@PathParam("id") Long id, @Context UriInfo uri) {
    return ApiResponse.ok("Barbería encontrada", service.findActiveById(id), uri);
  }

  @POST
  public Response create(@Valid CreateBarbershopRequest req, @Context UriInfo uri) {
    return ApiResponse.created("Barbería creada correctamente", service.create(req), uri);
  }
}
