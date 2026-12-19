package fl.code.modules.barbershop.application;

import fl.code.modules.barbershop.api.dto.request.CreateBarbershopRequest;
import fl.code.modules.barbershop.api.dto.response.BarbershopCreatedResponse;

/** Alta de barberías en la plataforma. Solo para el administrador del sistema. */
public interface BarbershopRegistrationService {

  /**
   * Crea la barbería y su administrador en una sola transacción.
   * Si falla el admin (por ejemplo, el correo ya existe), tampoco se guarda la barbería.
   *
   * @return barbería creada (inactiva) y su administrador
   * @throws fl.code.shared.error.BusinessException {@code USER_ALREADY_EXISTS} si el correo
   *         o el celular del dueño ya están registrados
   */
  BarbershopCreatedResponse register(CreateBarbershopRequest request);
}