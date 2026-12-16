package fl.code.modules.auth.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
      @NotBlank String mail,
      @NotBlank String password) {
}
