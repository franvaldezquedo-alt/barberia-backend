package fl.code.modules.barbershop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "barbershop")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Barbershop {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_barbershop")
  private Long idBarbershop;

  @Column(name = "name_barbershop", nullable = false)
  private String name;

  @Column(name = "number_phone_barbershop", nullable = false)
  private String whatsapp;

  @Transient
  private String status;


  @Column(name = "address_barbershop")
  private String address;

  @Column(name = "yape_number")
  private String numberYape;

  @Column(name = "yape_holder_barbershop")
  private String holderYape;

  @Column(name = "advance_percentage", nullable = false)
  private BigDecimal advancePercentage;

  @Column(name = "is_active_barbershop", nullable = false)
  private boolean active;

  @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
  private OffsetDateTime createdAt;

  @Column(name = "updated_at", nullable = false, columnDefinition = "timestamptz")
  private OffsetDateTime updatedAt;
}