package fl.code.modules.roles.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * Rol del sistema (tabla {@code role}).
 *
 * <p>Es un catálogo que se administra con scripts SQL, no desde la API. Por eso:
 * <ul>
 *   <li>No tiene setters ni constructor público: la aplicación nunca crea ni modifica roles.</li>
 *   <li>{@link Immutable} le indica a Hibernate que no revise cambios ni genere UPDATE,
 *       lo que además ahorra trabajo en cada flush.</li>
 * </ul>
 */
@Entity
@Immutable
@Table(name = "role")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Role {

  @Id
  @Column(name = "id_role")
  private Short id;

  @Column(name = "code_role", nullable = false, unique = true)
  private String code;

  @Column(name = "name_role", nullable = false)
  private String name;

  @Column(name = "description_role")
  private String description;

  /** Un rol inactivo existe pero no se puede asignar a usuarios nuevos. */
  @Column(name = "is_active_role", nullable = false)
  private boolean active;
}