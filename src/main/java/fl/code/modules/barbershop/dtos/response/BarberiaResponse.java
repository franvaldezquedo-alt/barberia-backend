package fl.code.modules.barbershop.dtos.response;

import lombok.Builder;

@Builder
public record BarberiaResponse(
      Long id,
      String nombre,
      String slug,
      String whatsapp,
      String estado
) {}