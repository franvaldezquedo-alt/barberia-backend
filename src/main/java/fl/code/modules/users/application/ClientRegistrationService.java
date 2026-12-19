package fl.code.modules.users.application;

import fl.code.modules.users.api.dto.request.RegisterClientRequest;
import fl.code.modules.users.api.dto.response.UserResponse;

/** Autoregistro de clientes desde la app. */
public interface ClientRegistrationService {

  /**
   * Registra un cliente con rol CLIENT y sin barbería.
   *
   * @throws fl.code.shared.error.BusinessException {@code USER_ALREADY_EXISTS} si el correo
   *         o el celular ya están registrados
   */
  UserResponse register(RegisterClientRequest request);
}