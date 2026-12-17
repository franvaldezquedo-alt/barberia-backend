package fl.code.modules.barbershop.dtos.response;

import lombok.Builder;

@Builder
public record BarbershopResponse(
      Long id,
      String name,
      String phone,
      boolean active)
{
}
