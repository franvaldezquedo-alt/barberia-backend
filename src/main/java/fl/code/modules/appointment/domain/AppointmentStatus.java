package fl.code.modules.appointment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Estado posible de una cita (tabla {@code appointment_status}).
 *
 * <p>Es un catálogo que se administra con SQL; la aplicación nunca lo modifica.
 */
@Entity
@Immutable
@Table(name = "appointment_status")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppointmentStatus {

  @Id
  @Column(name = "id_status")
  private Short id;

  @Column(name = "code_status", nullable = false)
  private String code;

  @Column(name = "name_status", nullable = false)
  private String name;

  @Column(name = "description_status")
  private String description;

  /**
   * Un estado final (atendida, cancelada, vencida...) ya no ocupa el horario del barbero.
   */
  @Column(name = "is_final_status", nullable = false)
  private boolean finalStatus;
}