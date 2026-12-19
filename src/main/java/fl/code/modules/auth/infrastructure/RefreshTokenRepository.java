package fl.code.modules.auth.infrastructure;

import fl.code.modules.auth.domain.RefreshToken;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

/** Acceso a la tabla {@code refresh_token}. Interno del módulo. */
@ApplicationScoped
public class RefreshTokenRepository implements PanacheRepositoryBase<RefreshToken, Long> {

  /**
   * Busca un token y bloquea su fila hasta el fin de la transacción.
   * Si dos pestañas hacen refresh con el mismo token a la vez, la segunda espera
   * y luego lo encuentra ya revocado.
   */
  public Optional<RefreshToken> findByHashForUpdate(String tokenHash) {
    return find("tokenHash", tokenHash)
          .withLock(LockModeType.PESSIMISTIC_WRITE)
          .firstResultOptional();
  }

  /** Revoca todos los tokens vigentes de una sesión (familia). */
  public int revokeFamily(UUID familyId, OffsetDateTime now) {
    return update("revokedAt = ?1 where familyId = ?2 and revokedAt is null", now, familyId);
  }

  /** Revoca todos los tokens vigentes de un usuario: cierra sesión en todos sus dispositivos. */
  public int revokeAllOfUser(Long userId, OffsetDateTime now) {
    return update("revokedAt = ?1 where userId = ?2 and revokedAt is null", now, userId);
  }
}