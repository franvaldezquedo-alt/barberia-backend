package fl.code.modules.users.dtos;

import fl.code.shared.validation.CellPhone;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAdminBarbershopRequest(
      @CellPhone String phone,
      @NotBlank @Email String mail,
      @NotBlank @Size(min = 8, max = 72) String password,
      @NotBlank @Size(max = 100) String name,
      @NotNull Long barbershopId
) {}
