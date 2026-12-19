package fl.code.modules.auth.application.token;

/**
 * Access token recién firmado.
 *
 * @param token            JWT firmado
 * @param expiresInSeconds segundos de validez; el front lo usa para programar el refresh
 */
public record IssuedAccessToken(String token, long expiresInSeconds) {

  /** Oculta el token para que nunca termine en un log. */
  @Override
  public String toString() {
    return "IssuedAccessToken[token=***, expiresInSeconds=%d]".formatted(expiresInSeconds);
  }
}