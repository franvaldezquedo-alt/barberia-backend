package fl.code.modules.users.application;

import fl.code.modules.users.domain.User;

/** Acceso a clientes registrados para el módulo de citas. */
public interface ClientProvider {

  /**
   * Obtiene un cliente activo.
   *
   * @param clientId id que viene del token, nunca del body
   * @throws fl.code.shared.error.BusinessException {@code USER_NOT_FOUND} si no existe,
   *         está inactivo o no tiene rol CLIENT
   */
  User getActiveClient(Long clientId);
}