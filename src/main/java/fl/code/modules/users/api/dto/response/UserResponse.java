package fl.code.modules.users.api.dto.response;

/**
 * Usuario tal como lo devuelve la API. Nunca incluye la contraseña ni su hash.
 *
 * @param id     identificador
 * @param phone  celular
 * @param mail   correo normalizado
 * @param name   nombre visible
 * @param role   código del rol, por ejemplo {@code "BARBER"}
 * @param active sí puede iniciar sesión
 */
public record UserResponse(Long id, String phone, String mail, String name, String role, boolean active) {
}