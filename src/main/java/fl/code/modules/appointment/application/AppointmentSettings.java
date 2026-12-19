package fl.code.modules.appointment.application;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;

/**
 * Reglas configurables de las citas ({@code app.appointment.*}).
 *
 * <p>Todas tienen valor por defecto. Para cambiarlas no hay que tocar el código:
 *
 * <pre>{@code
 * app.appointment.payment-window-minutes=30
 * app.appointment.max-pending-per-phone=2
 * app.appointment.max-query-range-days=31
 * }</pre>
 */
@ConfigMapping(prefix = "app.appointment")
public interface AppointmentSettings {

  /** Minutos que tiene el cliente para pagar el adelanto antes de perder el horario. */
  @WithDefault("30")
  int paymentWindowMinutes();

  /** Reservas pendientes de pago que puede tener a la vez un mismo celular. */
  @WithDefault("2")
  int maxPendingPerPhone();

  /** Días máximos que se pueden consultar de una vez en la agenda. */
  @WithDefault("31")
  int maxQueryRangeDays();
}