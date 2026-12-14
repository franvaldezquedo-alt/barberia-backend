package fl.code.modules.users.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "usuario")
@Getter
@Setter
public class User extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "barberia_id")
    private Long barberId;

    @Column(name = "usuario")
    private String user;

    @Column(name = "correo")
    private String mail;

    @Column(name = "clave_hash")
    private String passwordHash;

    @Column(name = "nombre")
    private String name;

    @Column(name = "rol")
    private String role;

    @Column(name = "activo")
    private Boolean active;

    @Column(name = "intentos_fallidos")
    private Short failedAttempts;

    @Column(name = "bloqueado_hasta")
    private OffsetDateTime blockedUntil;

    @Column(name = "ultimo_acceso")
    private OffsetDateTime lastAccess;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
