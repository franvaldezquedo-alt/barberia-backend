package fl.code.modules.barbershop.resourse;

import fl.code.modules.barbershop.dtos.request.CreateBarberiaRequest;
import fl.code.modules.barbershop.dtos.response.BarberiaCreadaResponse;
import fl.code.modules.barbershop.service.BarberiaService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/barberias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed("ADMINISTRATOR")
public class BarberiaResource {

  private final BarberiaService service;

  public BarberiaResource(BarberiaService service) {
    this.service = service;
  }

  @POST
  public Response crear(@Valid CreateBarberiaRequest req) {
    BarberiaCreadaResponse creada = service.crear(req);
    return Response.status(Response.Status.CREATED).entity(creada).build();
  }
}