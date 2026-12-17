package fl.code.modules.auth.repository;

import fl.code.modules.auth.model.RefreshToken;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class RefreshTokenRepository implements PanacheRepositoryBase<RefreshToken, Long> {

  /** Bloquea la fila para que dos peticiones no roten el mismo token a la vez. */
  public Optional<RefreshToken> findByHashForUpdate(String hash) {
    return find("tokenHash", hash)
          .withLock(LockModeType.PESSIMISTIC_WRITE)
          .firstResultOptional();
  }

  public void revokeFamily(UUID familyId, OffsetDateTime now) {
    update("revokedAt = ?1 where familyId = ?2 and revokedAt is null", now, familyId);
  }

  public void revokeAllOfUser(Long userId, OffsetDateTime now) {
    update("revokedAt = ?1 where userId = ?2 and revokedAt is null", now, userId);
  }
}
