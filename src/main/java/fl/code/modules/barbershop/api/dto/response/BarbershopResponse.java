package fl.code.modules.barbershop.api.dto.response;

/**
 * Datos públicos de una barbería.
 *
 * @param id     identificador
 * @param name   nombre comercial
 * @param phone  celular de contacto
 * @param active si acepta reservas
 */
public record BarbershopResponse(Long id, String name, String phone, boolean active) {
}