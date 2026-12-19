package fl.code.modules.auth.api.dto.response;

/**
 * Tokens de una sesión.
 *
 * <p>Uso en el front: envía {@code accessToken} en {@code Authorization: Bearer ...}
 * y, antes de que pasen {@code expiresIn} segundos, llama a {@code /api/auth/refresh}
 * con {@code refreshToken}.
 *
 * @param accessToken  JWT de corta duración
 * @param refreshToken token de un solo uso para renovar la sesión
 * @param expiresIn    segundos de validez del access token
 */
public record TokenResponse(String accessToken, String refreshToken, long expiresIn) {

  /** Oculta los tokens para que nunca terminen en un log. */
  @Override
  public String toString() {
    return "TokenResponse[accessToken=***, refreshToken=***, expiresIn=%d]".formatted(expiresIn);
  }
}