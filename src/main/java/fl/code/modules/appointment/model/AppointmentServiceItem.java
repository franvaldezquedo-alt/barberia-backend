package fl.code.modules.appointment.model;

import fl.code.modules.services.model.Service;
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
  private Service service;

  @Column(name = "price_applied", nullable = false)
  private BigDecimal priceApplied;

  @Column(name = "duration_applied", nullable = false)
  private Integer durationApplied;

  public static AppointmentServiceItem create(AppointmentServiceId id,
                                              Service service,
                                              BigDecimal priceApplied,
                                              Integer durationApplied) {
    AppointmentServiceItem item = new AppointmentServiceItem();
    item.id = id;
    item.service = service;
    item.priceApplied = priceApplied;
    item.durationApplied = durationApplied;
    return item;
  }
}
