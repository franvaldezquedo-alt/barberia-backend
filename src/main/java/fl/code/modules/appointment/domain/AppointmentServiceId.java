package fl.code.modules.appointment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** Clave compuesta de {@link AppointmentServiceItem}: una cita y un servicio. */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class AppointmentServiceId implements Serializable {

  @Column(name = "id_appointment")
  private Long appointmentId;

  @Column(name = "id_service")
  private Long serviceId;
}