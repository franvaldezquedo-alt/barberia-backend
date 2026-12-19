package fl.code.modules.users.application.mapper;

import fl.code.modules.users.api.dto.response.BarberSummaryResponse;
import fl.code.modules.users.api.dto.response.UserResponse;
import fl.code.modules.users.domain.User;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Convierte usuarios a DTOs de la API.
 *
 * <p>Ya no crea entidades: eso es responsabilidad de {@link User#create}.
 * Nunca expone el hash de la contraseña.
 */
@ApplicationScoped
public class UserMapper {

  public UserResponse toResponse(User user) {
    return new UserResponse(
          user.getId(),
          user.getPhone(),
          user.getMail(),
          user.getName(),
          user.roleCode(),
          user.isActive());
  }

  public BarberSummaryResponse toBarberSummary(User barber) {
    return new BarberSummaryResponse(barber.getId(), barber.getName());
  }
}