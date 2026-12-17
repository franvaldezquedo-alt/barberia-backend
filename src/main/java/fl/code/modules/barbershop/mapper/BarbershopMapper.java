package fl.code.modules.barbershop.mapper;

import fl.code.modules.barbershop.dtos.request.CreateBarbershopRequest;
import fl.code.modules.barbershop.dtos.response.BarbershopResponse;
import fl.code.modules.barbershop.model.Barbershop;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@ApplicationScoped
public class BarbershopMapper {

  /** Datos mínimos. Nace inactiva: dirección, Yape y adelanto los completa su admin. */
  public Barbershop toEntity(CreateBarbershopRequest req, OffsetDateTime now) {
    return Barbershop.builder()
          .name(req.nameBarbershop().trim())
          .phone(req.phone())
          .advancePercentage(BigDecimal.ZERO)
          .active(false)
          .createdAt(now)
          .updatedAt(now)
          .build();
  }

  public BarbershopResponse toResponse(Barbershop b) {
    return BarbershopResponse.builder()
          .id(b.getId())
          .name(b.getName())
          .phone(b.getPhone())
          .active(b.isActive())
          .build();
  }
}
