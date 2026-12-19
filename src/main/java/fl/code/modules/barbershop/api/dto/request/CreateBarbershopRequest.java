package fl.code.modules.barbershop.api.dto.request;

import fl.code.modules.users.application.command.NewStaffMember;
import fl.code.shared.validation.CellPhone;
import fl.code.shared.validation.Password;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Alta de una barbería con su dueño, que queda como ADMIN_BARBERSHOP.
 *
 * <p>Los nombres de los campos son los mismos de la versión anterior para no romper al front.
 *
 * <pre>{@code
 * POST /api/barberias
 * {
 *   "nameBarbershop": "Barbería El Tío",
 *   "nameOwner": "Juan Pérez",
 *   "phone": "987654321",
 *   "mail": "juan@mail.com",
 *   "temporalPassword": "Temporal123"
 * }
 * }</pre>
 *
 * @param nameBarbershop   nombre comercial
 * @param nameOwner        nombre del dueño
 * @param phone            celular de la barbería y del dueño
 * @param mail             correo con el que el dueño iniciará sesión
 * @param temporalPassword contraseña inicial que el dueño debe cambiar
 */
public record CreateBarbershopRequest(
      @NotBlank @Size(max = 100) String nameBarbershop,
      @NotBlank @Size(max = 100) String nameOwner,
      @CellPhone String phone,
      @NotBlank @Email @Size(max = 150) String mail,
      @Password String temporalPassword
) {

  /** Datos del dueño para crearlo como administrador de la barbería. */
  public NewStaffMember toOwner() {
    return new NewStaffMember(nameOwner, phone, mail, temporalPassword);
  }

  /** Oculta la contraseña para que nunca termine en un log. */
  @Override
  public String toString() {
    return "CreateBarbershopRequest[nameBarbershop=%s, nameOwner=%s, phone=%s, mail=%s, temporalPassword=***]"
          .formatted(nameBarbershop, nameOwner, phone, mail);
  }
}