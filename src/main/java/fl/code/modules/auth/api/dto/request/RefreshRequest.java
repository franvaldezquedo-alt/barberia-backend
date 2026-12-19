package fl.code.modules.auth.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Refresh token enviado para renovar o cerrar sesión.
 *
 * @param refreshToken token en texto plano recibido en el login o en el último refresh
 */
public record RefreshRequest(@NotBlank @Size(max = 100) String refreshToken) {

  /** Oculta el token para que nunca termine en un log. */
  @Override
  public String toString() {
    return "RefreshRequest[refreshToken=***]";
  }
}