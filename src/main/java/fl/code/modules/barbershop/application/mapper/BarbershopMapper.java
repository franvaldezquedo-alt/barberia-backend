package fl.code.modules.barbershop.application.mapper;

import fl.code.modules.barbershop.api.dto.response.BarbershopResponse;
import fl.code.modules.barbershop.domain.Barbershop;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Convierte barberías a DTOs de la API.
 *
 * <p>Ya no crea entidades: eso es responsabilidad de {@link Barbershop#register}.
 */
@ApplicationScoped
public class BarbershopMapper {

  public BarbershopResponse toResponse(Barbershop barbershop) {
    return new BarbershopResponse(
          barbershop.getId(),
          barbershop.getName(),
          barbershop.getPhone(),
          barbershop.isActive());
  }
}