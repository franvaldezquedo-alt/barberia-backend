package fl.code.modules.auth.application.token;

import fl.code.modules.auth.domain.AuthErrorCode;
import fl.code.modules.auth.domain.RefreshToken;
import fl.code.modules.auth.infrastructure.RefreshTokenRepository;
import fl.code.shared.error.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Implementación de {@link RefreshTokenManager}.
 *
 * <p>El token tiene 256 bits aleatorios codificados en Base64 URL-safe. En base de datos se
 * guarda su SHA-256. No hace falta BCrypt: un valor aleatorio de 256 bits no se puede adivinar
 * por fuerza bruta, y SHA-256 permite buscarlo por índice.
 */
@ApplicationScoped
public class DefaultRefreshTokenManager implements RefreshTokenManager {

  private static final int TOKEN_BYTES = 32;

  private final RefreshTokenRepository refreshTokenRepository;
  private final Duration validity;
  private final Clock clock;
  private final SecureRandom secureRandom = new SecureRandom();

  public DefaultRefreshTokenManager(RefreshTokenRepository refreshTokenRepository,
                                    @ConfigProperty(name = "app.refresh.duration-days") long durationDays,
                                    Clock clock) {
    this.refreshTokenRepository = refreshTokenRepository;
    this.validity = Duration.ofDays(durationDays);
    this.clock = clock;
  }

  @Override
  public String issue(Long userId) {
    return createToken(userId, UUID.randomUUID(), now());
  }

  @Override
  public RefreshTokenRotation rotate(String rawToken) {
    OffsetDateTime now = now();
    RefreshToken current = refreshTokenRepository.findByHashForUpdate(sha256(rawToken))
          .orElseThrow(() -> new BusinessException(AuthErrorCode.SESSION_EXPIRED));

    if (current.isRevoked()) {
      // Un token ya rotado volvió a usarse: alguien más lo tiene. Se cierra toda esa sesión.
      refreshTokenRepository.revokeFamily(current.getFamilyId(), now);
      throw new BusinessException(AuthErrorCode.SESSION_EXPIRED);
    }
    if (current.isExpired(now)) {
      throw new BusinessException(AuthErrorCode.SESSION_EXPIRED);
    }

    current.revoke(now);
    String newToken = createToken(current.getUserId(), current.getFamilyId(), now);
    return new RefreshTokenRotation(current.getUserId(), newToken);
  }

  @Override
  public void revokeSession(String rawToken) {
    refreshTokenRepository.findByHashForUpdate(sha256(rawToken))
          .ifPresent(token -> refreshTokenRepository.revokeFamily(token.getFamilyId(), now()));
  }

  @Override
  public void revokeAll(Long userId) {
    refreshTokenRepository.revokeAllOfUser(userId, now());
  }

  private String createToken(Long userId, UUID familyId, OffsetDateTime now) {
    byte[] bytes = new byte[TOKEN_BYTES];
    secureRandom.nextBytes(bytes);
    String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

    refreshTokenRepository.persist(RefreshToken.issue(userId, familyId, sha256(rawToken), now, validity));
    return rawToken;
  }

  private OffsetDateTime now() {
    return OffsetDateTime.now(clock);
  }

  private static String sha256(String value) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      // Toda JVM está obligada a incluir SHA-256; si falta, el entorno está roto.
      throw new IllegalStateException("SHA-256 no disponible", e);
    }
  }
}