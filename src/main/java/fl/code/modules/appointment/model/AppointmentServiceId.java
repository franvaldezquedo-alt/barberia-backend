package fl.code.modules.appointment.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@EqualsAndHashCode
public class AppointmentServiceId implements Serializable {

  @Column(name = "id_appointment")
  private Long appointmentId;

  @Column(name = "id_service")
  private Long serviceId;
}
