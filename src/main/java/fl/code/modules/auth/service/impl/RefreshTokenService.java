package fl.code.modules.auth.service.impl;

import fl.code.modules.auth.model.RefreshToken;
import fl.code.modules.auth.repository.RefreshTokenRepository;
import fl.code.modules.auth.service.IRefreshTokenService;
import fl.code.shared.exceptions.BusinessException;
import fl.code.shared.error.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Ciclo de vida del refresh token. No abre transacciones: las define quien lo llama,
 * porque al detectar un reúso hay que guardar la revocación aunque se lance un error.
 */
@ApplicationScoped
public class RefreshTokenService implements IRefreshTokenService {

  public record Rotation(Long userId, String refreshToken) {}

  private final RefreshTokenRepository repo;
  private final long durationDays;
  private final SecureRandom random = new SecureRandom();

  public RefreshTokenService(RefreshTokenRepository repo,
                             @ConfigProperty(name = "app.refresh.duration-days") long durationDays) {
    this.repo = repo;
    this.durationDays = durationDays;
  }

  /** Nuevo login: nueva familia. */
  public String issue(Long userId) {
    return create(userId, UUID.randomUUID(), OffsetDateTime.now());
  }

  /** Cambia el token usado por uno nuevo. Cada refresh token sirve una sola vez. */
  public Rotation rotate(String raw) {
    OffsetDateTime now = OffsetDateTime.now();
    RefreshToken current = repo.findByHashForUpdate(hash(raw))
          .orElseThrow(() -> new BusinessException(ErrorCode.SESSION_EXPIRED));

    if (current.isRevoked()) {
      // Alguien reutilizó un token ya cambiado: posible robo, se cierra esa sesión completa.
      repo.revokeFamily(current.getFamilyId(), now);
      throw new BusinessException(ErrorCode.SESSION_EXPIRED);
    }
    if (current.isExpired(now)) {
      throw new BusinessException(ErrorCode.SESSION_EXPIRED);
    }

    current.revoke(now);
    return new Rotation(current.getUserId(), create(current.getUserId(), current.getFamilyId(), now));
  }

  public void revokeSession(String raw) {
    repo.findByHashForUpdate(hash(raw))
          .ifPresent(t -> repo.revokeFamily(t.getFamilyId(), OffsetDateTime.now()));
  }

  public void revokeAll(Long userId) {
    repo.revokeAllOfUser(userId, OffsetDateTime.now());
  }

  private String create(Long userId, UUID familyId, OffsetDateTime now) {
    byte[] bytes = new byte[32];
    random.nextBytes(bytes);
    String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

    repo.persist(RefreshToken.builder()
          .userId(userId)
          .familyId(familyId)
          .tokenHash(hash(raw))
          .expiresAt(now.plusDays(durationDays))
          .createdAt(now)
          .build());
    return raw;
  }

  static String hash(String raw) {
    try {
      MessageDigest sha = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(sha.digest(raw.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
