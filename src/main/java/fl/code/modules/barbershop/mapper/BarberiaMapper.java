package fl.code.modules.barbershop.mapper;

import fl.code.modules.barbershop.dtos.request.CreateBarberiaRequest;
import fl.code.modules.barbershop.dtos.response.AdminBarberiaResponse;
import fl.code.modules.barbershop.dtos.response.BarberiaCreadaResponse;
import fl.code.modules.barbershop.dtos.response.BarberiaResponse;
import fl.code.modules.barbershop.model.Barbershop;
import fl.code.modules.barbershop.model.StatusBarbershop;
import fl.code.modules.users.model.User;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@ApplicationScoped
public class BarberiaMapper {

  /** Barbería mínima: el resto lo configura el ADMIN_BARBERIA. */
  public Barbershop toEntity(CreateBarberiaRequest req, OffsetDateTime now) {
    return Barbershop.builder()
          .name(req.nameBarbershop().trim())
          .whatsapp(req.phone())
          .status(StatusBarbershop.PENDIENTE)
          .advancePercentage(BigDecimal.ZERO)
          .active(false)
          .createdAt(now)
          .updatedAt(now)
          .build();
  }

  public BarberiaResponse toResponse(Barbershop b) {
    return BarberiaResponse.builder()
          .id(b.getIdBarbershop())
          .nombre(b.getName())
          .slug(null)
          .whatsapp(b.getWhatsapp())
          .estado(b.getStatus())
          .build();
  }

  public AdminBarberiaResponse toAdminResponse(User admin) {
    return AdminBarberiaResponse.builder()
          .id(admin.getId())
          .username(admin.getPhone())
          .correo(admin.getMail())
          .nombre(admin.getName())
          .build();
  }

  public BarberiaCreadaResponse toCreadaResponse(Barbershop b, User admin) {
    return BarberiaCreadaResponse.builder()
          .barberia(toResponse(b))
          .admin(toAdminResponse(admin))
          .build();
  }
}