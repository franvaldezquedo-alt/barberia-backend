package fl.code.shared.exceptions;

import fl.code.shared.error.ErrorCode;
import fl.code.shared.response.ErrorResponse;
import fl.code.shared.response.ErrorResponse.FieldError;
import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.List;

/** Único lugar que convierte excepciones en respuestas HTTP. */
public class ExceptionMappers {

  private static final Logger LOG = Logger.getLogger(ExceptionMappers.class);

  @ServerExceptionMapper
  public Response business(BusinessException e, UriInfo uri) {
    ErrorCode c = e.code();
    return build(c.status(), c.name(), c.message(), uri);
  }

  @ServerExceptionMapper
  public Response validation(ConstraintViolationException e, UriInfo uri) {
    List<FieldError> details = e.getConstraintViolations().stream()
          .map(v -> new FieldError(fieldName(v), v.getMessage()))
          .toList();
    return build(400, "VALIDATION_ERROR", "Revisa los datos ingresados", details, uri);
  }

  /** Petición sin token. */
  @ServerExceptionMapper
  public Response unauthorized(UnauthorizedException e, UriInfo uri) {
    return build(401, "UNAUTHORIZED", "Debes iniciar sesión", uri);
  }

  /** Token vencido o inválido. */
  @ServerExceptionMapper
  public Response authenticationFailed(AuthenticationFailedException e, UriInfo uri) {
    return build(401, "UNAUTHORIZED", "Debes iniciar sesión", uri);
  }

  @ServerExceptionMapper
  public Response forbidden(ForbiddenException e, UriInfo uri) {
    return build(403, "FORBIDDEN", "No tienes permiso para esta acción", uri);
  }

  /** Errores propios de JAX-RS: ruta inexistente, método no permitido, JSON mal formado... */
  @ServerExceptionMapper
  public Response http(WebApplicationException e, UriInfo uri) {
    int status = e.getResponse().getStatus();
    if (status >= 500) {
      return unexpected(e, uri);
    }
    return build(status, "HTTP_" + status, "No se pudo procesar la solicitud", uri);
  }

  @ServerExceptionMapper
  public Response unexpected(Exception e, UriInfo uri) {
    LOG.errorf(e, "Error no controlado en %s", path(uri));
    return build(500, "INTERNAL_ERROR", "Ocurrió un error, intenta nuevamente", uri);
  }

  private static Response build(int status, String code, String message, UriInfo uri) {
    return build(status, code, message, List.of(), uri);
  }

  private static Response build(int status, String code, String message,
                                List<FieldError> details, UriInfo uri) {
    return Response.status(status)
          .type(MediaType.APPLICATION_JSON)
          .entity(ErrorResponse.of(status, code, message, details, path(uri)))
          .build();
  }

  /** Sin query string, para no devolver datos sensibles que vengan en la URL. */
  private static String path(UriInfo uri) {
    return uri.getRequestUri().getPath();
  }

  /** "register.req.phone" -> "phone" */
  private static String fieldName(ConstraintViolation<?> v) {
    String path = v.getPropertyPath().toString();
    return path.substring(path.lastIndexOf('.') + 1);
  }
}
