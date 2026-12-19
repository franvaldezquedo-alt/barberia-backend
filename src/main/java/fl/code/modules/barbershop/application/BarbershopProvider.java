package fl.code.modules.barbershop.application;

import fl.code.modules.barbershop.domain.Barbershop;

/**
 * Acceso a barberías para otros módulos, principalmente {@code appointment}.
 *
 * <p>Devuelve la entidad para que quien reserva use sus reglas de dominio, por ejemplo
 * {@link Barbershop#advancePaymentFor}.
 */
public interface BarbershopProvider {

  /**
   * Obtiene una barbería que acepte reservas.
   *
   * @throws fl.code.shared.error.BusinessException {@code BARBERSHOP_NOT_FOUND} si no existe,
   *         {@code BARBERSHOP_INACTIVE} si existe pero no acepta reservas
   */
  Barbershop getBookableBarbershop(Long barbershopId);
}