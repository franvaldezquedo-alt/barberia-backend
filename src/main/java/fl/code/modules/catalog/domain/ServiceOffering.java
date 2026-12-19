package fl.code.modules.catalog.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Servicio que ofrece una barbería (corte, barba, tinte...). Tabla {@code service}.
 *
 * <p>Se llama {@code ServiceOffering} y no {@code Service} para no confundirla con la capa
 * de servicios ni con la anotación {@code @Service} de otros frameworks.
 *
 * <p>Precio y duración son los vigentes. La cita guarda su propia copia
 * ({@code price_applied}, {@code duration_applied}), así que cambiar el precio aquí
 * no altera las citas ya reservadas.
 */
@Entity
@Table(name = "service")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ServiceOffering {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_service")
  private Long id;

  @Column(name = "id_barbershop", nullable = false)
  private Long barbershopId;

  @Column(name = "name_service", nullable = false)
  private String name;

  /** Precio en soles. */
  @Column(name = "price_service", nullable = false)
  private BigDecimal price;

  /** Duración en minutos; con ella se calcula la hora de fin de la cita. */
  @Column(name = "duration_minutes", nullable = false)
  private Integer durationMinutes;

  @Column(name = "description_service")
  private String description;

  @Column(name = "image_url")
  private String imageUrl;

  /** Un servicio inactivo no se muestra ni se puede reservar, pero se conserva para el historial. */
  @Column(name = "is_active_service", nullable = false)
  private boolean active;
}