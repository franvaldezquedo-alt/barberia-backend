package fl.code.modules.users.api.dto.request;

import fl.code.shared.validation.CellPhone;
import fl.code.shared.validation.Password;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos de autoregistro de un cliente.
 *
 * <pre>{@code
 * POST /api/users/register
 * { "phone": "987654321", "mail": "fran@mail.com", "password": "secreta123", "name": "Fran" }
 * }</pre>
 */
public record RegisterClientRequest(
      @CellPhone String phone,
      @NotBlank @Email @Size(max = 150) String mail,
      @Password String password,
      @NotBlank @Size(max = 100) String name
) {

  /** Oculta la contraseña para que nunca termine en un log. */
  @Override
  public String toString() {
    return "RegisterClientRequest[phone=%s, mail=%s, password=***, name=%s]".formatted(phone, mail, name);
  }
}