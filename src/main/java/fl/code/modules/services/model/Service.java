package fl.code.modules.services.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "service")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Service {

  @Id
  @Column(name = "id_service")
  private Long id;

  @Column(name = "id_barbershop", nullable = false)
  private Long barbershopId;

  @Column(name = "name_service", nullable = false)
  private String name;

  @Column(name = "price_service", nullable = false)
  private BigDecimal price;

  @Column(name = "duration_minutes", nullable = false)
  private Integer durationMin;

  @Column(name = "description_service")
  private String description;

  @Column(name = "image_url")
  private String imageUrl;

  @Column(name = "is_active_service", nullable = false)
  private boolean active;
}
