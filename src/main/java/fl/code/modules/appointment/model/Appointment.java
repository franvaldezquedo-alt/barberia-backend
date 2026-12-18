package fl.code.modules.appointment.model;

import fl.code.modules.users.model.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "appointment")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Appointment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_appointment")
  private Long id;

  @Column(name = "code_appointment")
  private String code;

  @Column(name = "id_barbershop", nullable = false)
  private Long barbershopId;

  @Column(name = "id_barber", nullable = false)
  private Long barberId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_barber", insertable = false, updatable = false)
  private User barber;

  @Column(name = "id_client")
  private Long clientId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_client", insertable = false, updatable = false)
  private User client;

  @Column(name = "id_status", nullable = false)
  private Short statusId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_status", insertable = false, updatable = false)
  private AppointmentStatus status;

  @Column(name = "guest_name")
  private String guestName;

  @Column(name = "guest_phone")
  private String guestPhone;

  @Column(name = "start_at", nullable = false)
  private OffsetDateTime startAt;

  @Column(name = "end_at", nullable = false)
  private OffsetDateTime endAt;

  @Column(name = "advancement_pay")
  private BigDecimal advancementPay;

  @Column(name = "expires_at")
  private OffsetDateTime expiresAt;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  public void assignCode(String code) {
    this.code = code;
  }
}
