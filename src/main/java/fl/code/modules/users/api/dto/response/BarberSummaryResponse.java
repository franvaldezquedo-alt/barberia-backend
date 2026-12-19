package fl.code.modules.users.api.dto.response;

/**
 * Datos mínimos de un barbero para que el cliente lo elija al reservar.
 * No expone correo ni celular del personal.
 *
 * @param id   identificador del barbero
 * @param name nombre visible
 */
public record BarberSummaryResponse(Long id, String name) {
}