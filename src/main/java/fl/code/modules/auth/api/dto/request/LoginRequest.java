package fl.code.modules.auth.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Credenciales de inicio de sesión.
 *
 * <p>No usa {@code @Password} ni {@code @Email}: el login no debe revelar las reglas de formato.
 * Los {@code @Size} solo cortan entradas abusivas antes de llegar a BCrypt.
 *
 * @param mail     correo, se normaliza al buscar
 * @param password contraseña en texto plano
 */
public record LoginRequest(
      @NotBlank @Size(max = 150) String mail,
      @NotBlank @Size(max = 72) String password
) {

  /** Oculta la contraseña para que nunca termine en un log. */
  @Override
  public String toString() {
    return "LoginRequest[mail=%s, password=***]".formatted(mail);
  }
}