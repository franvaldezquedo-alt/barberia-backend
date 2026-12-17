package fl.code.modules.barbershop.resource;

import fl.code.modules.barbershop.dtos.request.CreateBarbershopRequest;
import fl.code.modules.barbershop.service.BarbershopService;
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
public class BarbershopResource {

  private final BarbershopService service;

  public BarbershopResource(BarbershopService service) {
    this.service = service;
  }

  @POST
  public Response create(@Valid CreateBarbershopRequest req) {
    return Response.status(Response.Status.CREATED).entity(service.create(req)).build();
  }
}
