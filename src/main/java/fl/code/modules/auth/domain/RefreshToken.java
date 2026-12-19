package fl.code.modules.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Refresh token emitido a un usuario (tabla {@code refresh_token}).
 *
 * <p>Solo se guarda el hash SHA-256. El token en texto plano lo tiene únicamente el cliente:
 * si alguien lee la base de datos, no puede usarlo.
 *
 * <p>Todos los tokens que nacen del mismo login comparten {@code familyId}. Si un token ya
 * rotado se vuelve a usar, se asume robo y se revoca la familia completa.
 */
@Entity
@Table(name = "refresh_token")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id_refresh_token")
  private Long id;

  @Column(name = "id_user", nullable = false)
  private Long userId;

  @Column(name = "id_family", nullable = false)
  private UUID familyId;

  @Column(name = "token_hash", nullable = false, unique = true)
  private String tokenHash;

  @Column(name = "expires_at", nullable = false)
  private OffsetDateTime expiresAt;

  @Column(name = "revoked_at")
  private OffsetDateTime revokedAt;

  @Column(name = "created_at", nullable = false, updatable = false)
  private OffsetDateTime createdAt;

  /**
   * Crea un token vigente.
   *
   * @param userId    dueño del token
   * @param familyId  familia (sesión) a la que pertenece
   * @param tokenHash hash SHA-256 del token en texto plano
   * @param now       momento de emisión
   * @param validity  duración del token
   */
  public static RefreshToken issue(Long userId, UUID familyId, String tokenHash,
                                   OffsetDateTime now, Duration validity) {
    RefreshToken token = new RefreshToken();
    token.userId = Objects.requireNonNull(userId, "userId");
    token.familyId = Objects.requireNonNull(familyId, "familyId");
    token.tokenHash = Objects.requireNonNull(tokenHash, "tokenHash");
    token.createdAt = Objects.requireNonNull(now, "now");
    token.expiresAt = now.plus(validity);
    return token;
  }

  public boolean isRevoked() {
    return revokedAt != null;
  }

  /** Un token vence exactamente en {@code expiresAt}, no un instante después. */
  public boolean isExpired(OffsetDateTime now) {
    return !expiresAt.isAfter(now);
  }

  /** Marca el token como usado o anulado. Revocar dos veces conserva la primera fecha. */
  public void revoke(OffsetDateTime now) {
    if (revokedAt == null) {
      revokedAt = now;
    }
  }
}