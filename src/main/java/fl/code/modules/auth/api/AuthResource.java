package fl.code.modules.auth.api;

import fl.code.modules.auth.api.dto.request.LoginRequest;
import fl.code.modules.auth.api.dto.request.RefreshRequest;
import fl.code.modules.auth.application.AuthService;
import fl.code.shared.web.ApiResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * Inicio, renovación y cierre de sesión.
 *
 * <p>Los tres son públicos: se identifican con credenciales o con el refresh token,
 * no con el access token, que puede estar vencido.
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

  private final AuthService authService;

  public AuthResource(AuthService authService) {
    this.authService = authService;
  }

  /** {@code POST /api/auth/login} */
  @POST
  @Path("/login")
  @PermitAll
  public Response login(@NotNull @Valid LoginRequest request, @Context UriInfo uriInfo) {
    return ApiResponse.ok("Sesión iniciada", authService.login(request), uriInfo);
  }

  /** {@code POST /api/auth/refresh} */
  @POST
  @Path("/refresh")
  @PermitAll
  public Response refresh(@NotNull @Valid RefreshRequest request, @Context UriInfo uriInfo) {
    return ApiResponse.ok("Sesión renovada", authService.refresh(request.refreshToken()), uriInfo);
  }

  /** {@code POST /api/auth/logout} */
  @POST
  @Path("/logout")
  @PermitAll
  public Response logout(@NotNull @Valid RefreshRequest request, @Context UriInfo uriInfo) {
    authService.logout(request.refreshToken());
    return ApiResponse.ok("Sesión cerrada", uriInfo);
  }
}