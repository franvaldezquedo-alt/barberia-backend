package fl.code.modules.appointment.domain;

import fl.code.modules.barbershop.domain.Barbershop;
import fl.code.modules.catalog.domain.ServiceOffering;
import fl.code.modules.users.domain.User;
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
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Cita reservada con un barbero (tabla {@code appointment}).
 *
 * <p>Se crea con {@link #reserve}, que calcula la hora de fin, el adelanto y el
 * vencimiento a partir de las reglas de la barbería y del servicio. Así esas cuentas no quedan
 * repartidas en los servicios.
 *
 * <p>La barbería se guarda como id y no como relación JPA: la cita no necesita navegar a ella,
 * y así se evita cargarla en cada consulta.
 */
@Entity
@Table(name = "appointment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Appointment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_appointment")
  private Long id;

  /** Código que ve el cliente, por ejemplo {@code APT-7KQ2M9XD}. No es secuencial. */
  @Column(name = "code_appointment", nullable = false, updatable = false)
  private String code;

  @Column(name = "id_barbershop", nullable = false, updatable = false)
  private Long barbershopId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_barber", nullable = false)
  private User barber;

  /** Cliente registrado. Es {@code null} cuando reserva un invitado ({@link #guestName}). */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "id_client")
  private User client;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_status", nullable = false)
  private AppointmentStatus status;

  @Column(name = "guest_name")
  private String guestName;

  @Column(name = "guest_phone")
  private String guestPhone;

  @Column(name = "start_at", nullable = false)
  private OffsetDateTime startAt;

  @Column(name = "end_at", nullable = false)
  private OffsetDateTime endAt;

  /** Adelanto en soles que el cliente debe pagar por Yape para confirmar. */
  @Column(name = "advancement_pay")
  private BigDecimal advancePayment;

  /** Hasta cuándo se respeta el horario sin pago. Después la cita deja de bloquear al barbero. */
  @Column(name = "expires_at")
  private OffsetDateTime expiresAt;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  /**
   * Reserva una cita pendiente de pago, para un invitado o para un cliente registrado.
   *
   * <p>La entidad queda lista, pero no guardada. Quien la crea debe validar el cruce de horarios
   * con {@link #getStartAt()} y {@link #getEndAt()} antes de persistirla.
   *
   * @param booker quien reserva; define si se llena {@code id_client} o {@code guest_*}
   */
  public static Appointment reserve(String code,
                                    Barbershop barbershop,
                                    User barber,
                                    ServiceOffering service,
                                    AppointmentStatus pendingStatus,
                                    Booker booker,
                                    OffsetDateTime startAt,
                                    OffsetDateTime now,
                                    Duration paymentWindow) {
    Appointment appointment = new Appointment();
    appointment.code = Objects.requireNonNull(code, "code");
    appointment.barbershopId = barbershop.getId();
    appointment.barber = Objects.requireNonNull(barber, "barber");
    appointment.status = Objects.requireNonNull(pendingStatus, "pendingStatus");
    appointment.startAt = Objects.requireNonNull(startAt, "startAt");
    appointment.endAt = startAt.plusMinutes(service.getDurationMinutes());
    appointment.advancePayment = barbershop.advancePaymentFor(service.getPrice());
    appointment.expiresAt = now.plus(paymentWindow);
    appointment.createdAt = now;
    appointment.updatedAt = now;

    switch (Objects.requireNonNull(booker, "booker")) {
      case Guest guest -> {
        appointment.guestName = guest.name();
        appointment.guestPhone = guest.phone();
      }
      case RegisteredClient registered -> appointment.client = registered.client();
    }
    return appointment;
  }
}