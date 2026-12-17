package fl.code.modules.roles.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "role")
@Getter
@Setter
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

  @Column(name = "is_active_role", nullable = false)
  private boolean active;
}
