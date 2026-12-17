package fl.code.modules.barbershop.dtos.response;


import fl.code.modules.auth.dtos.response.UserResponse;

public record BarbershopCreatedResponse(
      BarbershopResponse barbershop,
      UserResponse admin)
{}
