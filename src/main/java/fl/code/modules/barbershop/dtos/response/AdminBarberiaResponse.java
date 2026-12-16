package fl.code.modules.barbershop.dtos.response;

import lombok.Builder;

@Builder
public record AdminBarberiaResponse(
      Long id,
      String username,
      String correo,
      String nombre
) {}