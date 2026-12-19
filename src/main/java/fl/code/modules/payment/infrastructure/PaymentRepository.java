package fl.code.modules.payment.infrastructure;

import fl.code.modules.payment.domain.Payment;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Collection;
import java.util.List;

/**
 * Acceso a la tabla {@code payment}.
 *
 * <p>Es interno del módulo: otros módulos deben usar
 * {@link fl.code.modules.payment.application.PaymentQueryService}.
 */
@ApplicationScoped
public class PaymentRepository implements PanacheRepositoryBase<Payment, Long> {

  /**
   * Pagos con número de operación de varias citas, del más reciente al más antiguo.
   * Con ese orden, el primer pago de cada cita es el vigente.
   *
   * @param appointmentIds citas a consultar; no debe estar vacía
   * @return pagos ordenados por fecha descendente
   */
  public List<Payment> findWithOperationByAppointmentIds(Collection<Long> appointmentIds) {
    return list(
          "appointmentId in :appointmentIds and operationNumber is not null",
          Sort.descending("createdAt", "id"),
          Parameters.with("appointmentIds", appointmentIds));
  }
}