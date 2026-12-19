package fl.code.modules.auth.api;

import fl.code.modules.auth.api.dto.request.ChangePasswordRequest;
import fl.code.modules.auth.application.PasswordService;
import fl.code.shared.security.CurrentUser;
import fl.code.shared.web.ApiResponse;
import io.quarkus.security.Authenticated;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

/**
 * Cambio de contraseña del usuario autenticado, con cualquier rol.
 *
 * <p>La URL está bajo {@code /api/users} porque para el front es una acción sobre "mi cuenta",
 * pero el código vive en {@code auth}, que es el dueño de las credenciales.
 */
@Path("/api/users/me/password")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
public class PasswordResource {

  private final PasswordService passwordService;
  private final CurrentUser currentUser;

  public PasswordResource(PasswordService passwordService, CurrentUser currentUser) {
    this.passwordService = passwordService;
    this.currentUser = currentUser;
  }

  /** {@code PUT /api/users/me/password}. Después del cambio, el front debe pedir login de nuevo. */
  @PUT
  public Response changePassword(@NotNull @Valid ChangePasswordRequest request, @Context UriInfo uriInfo) {
    passwordService.changePassword(currentUser.userId(), request);
    return ApiResponse.ok("Contraseña actualizada, vuelve a iniciar sesión", uriInfo);
  }
}