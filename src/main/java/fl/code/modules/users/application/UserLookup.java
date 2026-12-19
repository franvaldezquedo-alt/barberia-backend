package fl.code.modules.users.application;

import fl.code.modules.users.domain.User;

import java.util.Optional;

/**
 * Búsqueda de usuarios para otros módulos, principalmente {@code auth}.
 *
 * <p>Devuelve la entidad gestionada: si quien la llama está en una transacción,
 * puede usar sus métodos de dominio ({@code registerAccess}, {@code changePassword})
 * y los cambios se guardan al confirmar la transacción.
 */
public interface UserLookup {

  /**
   * Busca por correo, esté activo o no. El correo se normaliza aquí, así que puede venir tal cual
   * lo escribió el usuario.
   */
  Optional<User> findByMail(String mail);

  /** Usuario activo por id; vacío si no existe o fue desactivado. */
  Optional<User> findActiveById(Long userId);

  /**
   * Usuario por id, esté activo o no.
   *
   * @throws fl.code.shared.error.BusinessException {@code USER_NOT_FOUND}
   */
  User getById(Long userId);
}