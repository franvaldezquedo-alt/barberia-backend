package fl.code.modules.barbershop.dtos.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateBarberiaRequest(

      @NotBlank
      @Size(max = 100)
      String nameBarbershop,

      @NotBlank
      @Size(max = 100)
      String nameOwner,

      @NotBlank
      @Pattern(regexp = "^9[0-9]{8}$", message = "El celular debe tener 9 dígitos y empezar con 9")
      String phone,

      @NotBlank
      @Email
      String mail,

      @NotBlank
      @Size(min = 8, max = 72)
      String temporalPassword
) {}