package fl.code.modules.users.api.dto.request;

import fl.code.modules.users.application.command.NewStaffMember;
import fl.code.shared.validation.CellPhone;
import fl.code.shared.validation.Password;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Alta de un barbero. No trae {@code barbershopId}: se toma del token del admin,
 * así un admin no puede crear barberos en otra barbería.
 */
public record CreateBarberRequest(
      @CellPhone String phone,
      @NotBlank @Email @Size(max = 150) String mail,
      @Password String password,
      @NotBlank @Size(max = 100) String name
) {

  public NewStaffMember toNewStaffMember() {
    return new NewStaffMember(name, phone, mail, password);
  }

  /** Oculta la contraseña para que nunca termine en un log. */
  @Override
  public String toString() {
    return "CreateBarberRequest[phone=%s, mail=%s, password=***, name=%s]".formatted(phone, mail, name);
  }
}