package fl.code.modules.users.application;

import fl.code.modules.users.domain.User;

/** Acceso a barberos para el módulo de citas. */
public interface BarberProvider {

  /**
   * Obtiene un barbero activo de la barbería y bloquea su fila hasta el fin de la transacción.
   *
   * <p>El bloqueo hace que las reservas simultáneas de un mismo barbero se procesen una por una,
   * así la validación de cruce de horarios siempre ve las citas recién creadas.
   * Debe llamarse dentro de una transacción; si no la hay, lanza {@code TransactionalException}.
   *
   * @throws fl.code.shared.error.BusinessException {@code BARBER_NOT_FOUND} si no existe,
   *         está inactivo, no es barbero o trabaja en otra barbería
   */
  User lockBookableBarber(Long barberId, Long barbershopId);
}