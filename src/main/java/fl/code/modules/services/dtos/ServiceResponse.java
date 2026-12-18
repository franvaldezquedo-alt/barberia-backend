package fl.code.modules.services.dtos;

import java.math.BigDecimal;

public record ServiceResponse(
      Long id,
      Long barbershopId,
      String name,
      String description,
      BigDecimal price,
      Integer durationMin,
      String imageUrl
) {}
