package fl.code.modules.appointment.application;

import java.util.Objects;

/**
 * Qué parte de la agenda puede ver quien consulta.
 *
 * <p>Lo arma el resource a partir del token. El servicio no lee el JWT: solo recibe
 * el alcance ya decidido, y por eso se puede probar sin seguridad.
 *
 * <pre>{@code
 * AppointmentScope.wholeBarbershop(1L);    // admin: todas las citas de la barbería 1
 * AppointmentScope.singleBarber(1L, 7L);   // barbero 7: solo sus citas
 * }</pre>
 *
 * @param barbershopId barbería consultada
 * @param barberId     barbero al que se restringe, o {@code null} para toda la barbería
 */
public record AppointmentScope(Long barbershopId, Long barberId) {

  public AppointmentScope {
    Objects.requireNonNull(barbershopId, "barbershopId");
  }

  public static AppointmentScope wholeBarbershop(Long barbershopId) {
    return new AppointmentScope(barbershopId, null);
  }

  public static AppointmentScope singleBarber(Long barbershopId, Long barberId) {
    return new AppointmentScope(barbershopId, Objects.requireNonNull(barberId, "barberId"));
  }
}