package fl.code.modules.users.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAdminBarbershopRequest(
      @NotBlank @Size(min = 3, max = 50) String username,
      @NotBlank @Email String mail,
      @NotBlank @Size(min = 8, max = 72) String password,
      @NotBlank String name,
      @NotNull Long barberId
) {}
