package fl.code.modules.users.api.dto.request;

import fl.code.modules.users.application.command.NewStaffMember;
import fl.code.shared.validation.CellPhone;
import fl.code.shared.validation.Password;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Alta manual de un administrador para una barbería existente (solo ADMINISTRATOR).
 *
 * <p>Lo normal es que el admin se cree junto con la barbería; este endpoint sirve
 * para agregar un segundo admin o reemplazar al primero.
 */
public record CreateAdminBarbershopRequest(
      @CellPhone String phone,
      @NotBlank @Email @Size(max = 150) String mail,
      @Password String password,
      @NotBlank @Size(max = 100) String name,
      @NotNull @Positive Long barbershopId
) {

  public NewStaffMember toNewStaffMember() {
    return new NewStaffMember(name, phone, mail, password);
  }

  /** Oculta la contraseña para que nunca termine en un log. */
  @Override
  public String toString() {
    return "CreateAdminBarbershopRequest[phone=%s, mail=%s, password=***, name=%s, barbershopId=%s]"
          .formatted(phone, mail, name, barbershopId);
  }
}