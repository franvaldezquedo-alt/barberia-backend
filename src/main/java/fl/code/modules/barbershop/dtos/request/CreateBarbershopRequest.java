package fl.code.modules.barbershop.dtos.request;

import fl.code.shared.validation.CellPhone;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBarbershopRequest(
      @NotBlank @Size(max = 100) String nameBarbershop,
      @NotBlank @Size(max = 100) String nameOwner,
      @CellPhone String phone,
      @NotBlank @Email String mail,
      @NotBlank @Size(min = 8, max = 72) String temporalPassword
) {}
