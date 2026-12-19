package fl.code.modules.payment.application.impl;

import fl.code.modules.payment.application.PaymentQueryService;
import fl.code.modules.payment.domain.Payment;
import fl.code.modules.payment.infrastructure.PaymentRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementación de {@link PaymentQueryService}.
 *
 * <p>No abre transacción: se ejecuta dentro de la transacción de quien la llama.
 */
@ApplicationScoped
public class DefaultPaymentQueryService implements PaymentQueryService {

  private final PaymentRepository paymentRepository;

  public DefaultPaymentQueryService(PaymentRepository paymentRepository) {
    this.paymentRepository = paymentRepository;
  }

  @Override
  public Map<Long, String> findLatestOperationNumbers(Collection<Long> appointmentIds) {
    // Un IN con lista vacía genera SQL inválido; además no hay nada que consultar.
    if (appointmentIds == null || appointmentIds.isEmpty()) {
      return Map.of();
    }

    // El repositorio devuelve del más reciente al más antiguo: ante un duplicado
    // se conserva el primero, que es el pago vigente.
    return paymentRepository.findWithOperationByAppointmentIds(appointmentIds).stream()
          .collect(Collectors.toUnmodifiableMap(
                Payment::getAppointmentId,
                Payment::getOperationNumber,
                (latest, older) -> latest));
  }
}