package fl.code.modules.users.validations;

import fl.code.modules.roles.model.Role;
import fl.code.modules.users.model.NewUser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import java.util.regex.Pattern;

@ApplicationScoped
public class UserRulesValidator {
  private static final Pattern CELULAR = Pattern.compile("^9[0-9]{8}$");

  public void validate(NewUser u, Role role) {
    if ("CLIENTE".equals(role.getCode()) && !CELULAR.matcher(u.phone()).matches()) {
      throw new BadRequestException("Para clientes, el teléfono debe tener 9 dígitos y empezar con 9");
    }
    validarBarberia(role.getCode(), u.barberiaId());
  }

  private void validarBarberia(String role, Long barberiaId) {
    boolean requiere = "ADMIN_BARBERSHOP".equals(role) || "BARBER".equals(role);
    if (requiere && barberiaId == null) {
      throw new BadRequestException("El rol " + role + " requiere barberiaId");
    }
    if (!requiere && barberiaId != null) {
      throw new BadRequestException("El rol " + role + " no debe tener barberiaId");
    }
  }
}
