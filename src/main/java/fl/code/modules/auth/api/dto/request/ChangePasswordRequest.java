package fl.code.modules.auth.api.dto.request;

import fl.code.shared.validation.Password;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cambio de contraseña.
 *
 * @param currentPassword contraseña actual, para confirmar que es el dueño de la cuenta
 * @param newPassword     contraseña nueva, debe cumplir {@link Password}
 */
public record ChangePasswordRequest(
      @NotBlank @Size(max = 72) String currentPassword,
      @Password String newPassword
) {

  /** Oculta las contraseñas para que nunca terminen en un log. */
  @Override
  public String toString() {
    return "ChangePasswordRequest[currentPassword=***, newPassword=***]";
  }
}