package fl.code.modules.users.model;

import fl.code.modules.roles.model.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/** Sin setters: el estado solo cambia con métodos que dicen qué está pasando. */
@Entity
@Table(name = "users")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Long id;

    @Column(name = "id_barbershop")
    private Long barbershopId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_role", nullable = false)
    private Role role;

    @Column(name = "number_phone_user")
    private String phone;

    @Column(name = "mail_user", nullable = false)
    private String mail;

    @Column(name = "password_user", nullable = false)
    private String passwordHash;

    @Column(name = "name_user", nullable = false)
    private String name;

    @Column(name = "is_active_user", nullable = false)
    private boolean active;

    @Column(name = "last_access_user")
    private OffsetDateTime lastAccess;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public void changePassword(String newHash, OffsetDateTime now) {
        this.passwordHash = newHash;
        this.updatedAt = now;
    }

    public void registerAccess(OffsetDateTime now) {
        this.lastAccess = now;
    }
}
