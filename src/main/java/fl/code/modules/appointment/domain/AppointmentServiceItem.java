package fl.code.modules.appointment.domain;

import fl.code.modules.catalog.domain.ServiceOffering;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Servicio incluido en una cita (tabla {@code appointment_service}).
 *
 * <p>Guarda una copia del precio y la duración al momento de reservar. Si la barbería sube
 * el precio mañana, las citas ya reservadas mantienen el precio que vio el cliente.
 */
@Entity
@Table(name = "appointment_service")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppointmentServiceItem {

  @EmbeddedId
  private AppointmentServiceId id;

  @MapsId("serviceId")
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_service", nullable = false)
  private ServiceOffering service;

  @Column(name = "price_applied", nullable = false)
  private BigDecimal priceApplied;

  @Column(name = "duration_applied", nullable = false)
  private Integer durationApplied;

  /**
   * Copia el precio y la duración vigentes del servicio.
   *
   * @param appointment cita ya persistida (necesita su id)
   * @param service     servicio reservado
   */
  public static AppointmentServiceItem snapshotOf(Appointment appointment, ServiceOffering service) {
    Objects.requireNonNull(appointment.getId(), "La cita debe estar guardada antes de agregarle servicios");

    AppointmentServiceItem item = new AppointmentServiceItem();
    item.id = new AppointmentServiceId(appointment.getId(), service.getId());
    item.service = service;
    item.priceApplied = service.getPrice();
    item.durationApplied = service.getDurationMinutes();
    return item;
  }
}