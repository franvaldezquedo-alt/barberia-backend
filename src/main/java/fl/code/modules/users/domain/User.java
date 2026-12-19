package fl.code.modules.users.domain;

import fl.code.modules.roles.domain.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Usuario del sistema (tabla {@code users}): administrador, admin de barbería, barbero o cliente.
 *
 * <p>No tiene setters ni builder. Se crea con {@link #create} y su estado solo cambia
 * con métodos que dicen qué está pasando ({@link #changePassword}, {@link #registerAccess}).
 * Así nunca existe un usuario a medio construir.
 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_user")
  private Long id;

  /** Barbería del usuario. Solo ADMIN_BARBERSHOP y BARBER la tienen; ver {@link UserRules}. */
  @Column(name = "id_barbershop")
  private Long barbershopId;

  /** EAGER a propósito: el rol se necesita siempre (token, respuestas) y es un catálogo pequeño. */
  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "id_role", nullable = false)
  private Role role;

  @Column(name = "number_phone_user")
  private String phone;

  /** Siempre normalizado con {@link EmailNormalizer}. */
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

  /**
   * Crea un usuario activo.
   *
   * <p>No valida la regla de barbería por rol: eso lo hace {@link UserRules} antes de llamar
   * a este método, porque necesita el {@code RoleCode} y no la entidad {@link Role}.
   *
   * @param role         rol activo ya cargado
   * @param barbershopId barbería, o {@code null} si el rol no la requiere
   * @param phone        celular
   * @param mail         correo ya normalizado
   * @param name         nombre visible
   * @param passwordHash hash de la contraseña, nunca el texto plano
   * @param now          fecha de creación
   */
  public static User create(Role role, Long barbershopId, String phone, String mail,
                            String name, String passwordHash, OffsetDateTime now) {
    User user = new User();
    user.role = Objects.requireNonNull(role, "role");
    user.barbershopId = barbershopId;
    user.phone = phone;
    user.mail = Objects.requireNonNull(mail, "mail");
    user.name = Objects.requireNonNull(name, "name");
    user.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
    user.active = true;
    user.createdAt = Objects.requireNonNull(now, "now");
    user.updatedAt = now;
    return user;
  }

  /** Código del rol, el mismo que va en el JWT (por ejemplo {@code "BARBER"}). */
  public String roleCode() {
    return role.getCode();
  }

  /**
   * Reemplaza la contraseña.
   *
   * @param newPasswordHash hash de la nueva contraseña
   * @param now             momento del cambio
   */
  public void changePassword(String newPasswordHash, OffsetDateTime now) {
    this.passwordHash = Objects.requireNonNull(newPasswordHash, "newPasswordHash");
    this.updatedAt = now;
  }

  /** Registra un inicio de sesión exitoso. No toca {@code updatedAt}: no es un cambio de datos. */
  public void registerAccess(OffsetDateTime now) {
    this.lastAccess = now;
  }
}