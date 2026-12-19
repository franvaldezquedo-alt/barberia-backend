package fl.code.modules.payment.application;

import java.util.Collection;
import java.util.Map;

/** Consultas de pagos que necesitan otros módulos. */
public interface PaymentQueryService {

  /**
   * Número de operación del pago más reciente de cada cita.
   * @param appointmentIds citas a consultar
   * @return mapa inmutable {@code idCita → númeroDeOperación}; las citas sin pago no aparecen
   */
  Map<Long, String> findLatestOperationNumbers(Collection<Long> appointmentIds);
}