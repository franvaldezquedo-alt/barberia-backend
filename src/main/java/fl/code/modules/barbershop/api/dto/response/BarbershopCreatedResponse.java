package fl.code.modules.barbershop.api.dto.response;

import fl.code.modules.users.api.dto.response.UserResponse;

/**
 * Resultado de registrar una barbería: la barbería y el administrador creado con ella.
 *
 * @param barbershop barbería creada, inactiva hasta que se configure
 * @param admin      administrador de la barbería
 */
public record BarbershopCreatedResponse(BarbershopResponse barbershop, UserResponse admin) {
}