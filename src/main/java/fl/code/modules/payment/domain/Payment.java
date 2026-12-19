package fl.code.modules.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Pago del adelanto de una cita (tabla {@code payment}).
 *
 * <p>Por ahora el pago es manual con Yape: el cliente envía el número de operación y la
 * barbería lo valida. Una cita puede tener varios intentos de pago; el vigente es el más reciente.
 *
 * <p>Guarda {@code appointmentId} como id y no como relación JPA, para que este módulo
 * no dependa de {@code appointment} y no se forme un ciclo entre ambos.
 */
@Entity
@Table(name = "payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_payment")
  private Long id;

  @Column(name = "id_appointment", nullable = false)
  private Long appointmentId;

  /** Número de operación que muestra Yape al pagar. Puede ser nulo si aún no se registró. */
  @Column(name = "operation_number")
  private String operationNumber;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;
}