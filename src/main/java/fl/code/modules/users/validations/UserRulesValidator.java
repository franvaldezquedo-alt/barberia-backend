package fl.code.modules.users.validations;

import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.Role;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.BadRequestException;
import java.util.regex.Pattern;

@ApplicationScoped
public class UserRulesValidator {
  private static final Pattern USERNAME = Pattern.compile("^[a-z0-9._-]{4,30}$");
  private static final Pattern CELULAR = Pattern.compile("^9[0-9]{8}$");

  public void validate(NewUser u) {
    validarRol(u.role());
    validarUsername(u.role(), u.username());
    validarBarberia(u.role(), u.barberiaId());
  }

  private void validarRol(String role) {
    if (!Role.ALL.contains(role)) {
      throw new BadRequestException("Rol no válido: " + role);
    }
  }

  private void validarUsername(String role, String username) {
    if (!USERNAME.matcher(username).matches()) {
      throw new BadRequestException(
            "El usuario debe tener de 4 a 30 caracteres: minúsculas, números, punto, guion o guion bajo");
    }
    boolean esCliente = Role.CLIENTE.equals(role);
    if (esCliente != CELULAR.matcher(username).matches()) {
      throw new BadRequestException(esCliente
            ? "Para clientes, el usuario debe ser su celular (9 dígitos, empieza con 9)"
            : "Solo los clientes pueden usar un número de celular como usuario");
    }
  }

  private void validarBarberia(String role, Long barberiaId) {
    boolean requiere = Role.CON_BARBERIA.contains(role);
    if (requiere && barberiaId == null) {
      throw new BadRequestException("El rol " + role + " requiere barberiaId");
    }
    if (!requiere && barberiaId != null) {
      throw new BadRequestException("El rol " + role + " no debe tener barberiaId");
    }
  }
}
