package fl.code.modules.barbershop.domain;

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
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Barbería registrada en la plataforma (tabla {@code barbershop}).
 *
 * <p>Nace inactiva y con 0 % de adelanto. Su administrador completa después la dirección,
 * los datos de Yape y el porcentaje, y recién entonces se activa para recibir reservas.
 */
@Entity
@Table(name = "barbershop")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Barbershop {

  private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);

  /** Decimales del monto en soles. */
  private static final int MONEY_SCALE = 2;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_barbershop")
  private Long id;

  @Column(name = "name_barbershop", nullable = false)
  private String name;

  @Column(name = "address_barbershop")
  private String address;

  @Column(name = "number_phone_barbershop", nullable = false)
  private String phone;

  @Column(name = "yape_number")
  private String yapeNumber;

  @Column(name = "yape_holder_barbershop")
  private String yapeHolder;

  /** Porcentaje del precio que se cobra como adelanto al reservar, de 0 a 100. */
  @Column(name = "advance_percentage", nullable = false)
  private BigDecimal advancePercentage;

  /** Solo una barbería activa aparece en el listado público y acepta reservas. */
  @Column(name = "is_active_barbershop", nullable = false)
  private boolean active;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false)
  private OffsetDateTime updatedAt;

  /**
   * Registra una barbería con los datos mínimos.
   *
   * @param name  nombre comercial
   * @param phone celular de contacto
   * @param now   fecha de registro
   * @return barbería inactiva y sin adelanto configurado
   */
  public static Barbershop register(String name, String phone, OffsetDateTime now) {
    Barbershop barbershop = new Barbershop();
    barbershop.name = Objects.requireNonNull(name, "name").trim();
    barbershop.phone = Objects.requireNonNull(phone, "phone").trim();
    barbershop.advancePercentage = BigDecimal.ZERO;
    barbershop.active = false;
    barbershop.createdAt = Objects.requireNonNull(now, "now");
    barbershop.updatedAt = now;
    return barbershop;
  }

  /** Indica si la barbería puede recibir reservas. */
  public boolean acceptsBookings() {
    return active;
  }

  /**
   * Monto del adelanto para un servicio, redondeado a céntimos.
   *
   * <pre>{@code
   * // advancePercentage = 30
   * barbershop.advancePaymentFor(new BigDecimal("25.00")); // 7.50
   * }</pre>
   *
   * @param servicePrice precio del servicio en soles
   * @return adelanto en soles, con 2 decimales
   */
  public BigDecimal advancePaymentFor(BigDecimal servicePrice) {
    return Objects.requireNonNull(servicePrice, "servicePrice")
          .multiply(advancePercentage)
          .divide(ONE_HUNDRED, MONEY_SCALE, RoundingMode.HALF_UP);
  }
}