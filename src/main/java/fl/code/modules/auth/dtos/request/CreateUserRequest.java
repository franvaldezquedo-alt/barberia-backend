package fl.code.modules.auth.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
      @NotBlank @Size(min = 3, max = 50) String username,
      @NotBlank @Email String mail,
      @NotBlank @Size(min = 8, max = 72) String password,   // BCrypt solo usa hasta 72 bytes
      @NotBlank String name,
      @NotBlank String role) {
}
