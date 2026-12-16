package fl.code.modules.barbershop.dtos.response;

import lombok.Builder;

@Builder
public record BarberiaCreadaResponse(
      BarberiaResponse barberia,
      AdminBarberiaResponse admin
) {}