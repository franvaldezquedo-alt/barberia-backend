package fl.code.shared.web;

import fl.code.shared.error.BusinessException;
import fl.code.shared.error.CommonErrorCode;
import fl.code.shared.error.ErrorCode;
import fl.code.shared.web.ErrorResponse.FieldError;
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

import java.util.Comparator;
import java.util.List;

/**
 * Único punto donde las excepciones se convierten en respuestas HTTP.
 *
 * <p>Quarkus elige el mapper del tipo más específico, así que
 * {@link #mapUnexpected(Exception, UriInfo)} solo atrapa lo que nadie más manejó.
 * Los errores 5xx se registran en el log con su stack trace. Los 4xx no, porque
 * son errores del cliente y llenarían el log de ruido.
 */
public class GlobalExceptionMapper {

  private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

  /** Reglas de negocio incumplidas lanzadas por los módulos. */
  @ServerExceptionMapper
  public Response mapBusiness(BusinessException exception, UriInfo uriInfo) {
    ErrorCode errorCode = exception.errorCode();
    if (errorCode.httpStatus() >= 500) {
      LOG.errorf(exception, "Error %s en %s", errorCode.name(), RequestPaths.of(uriInfo));
    }
    return respond(errorCode, List.of(), uriInfo);
  }

  /** Fallos de Bean Validation ({@code @Valid}, {@code @NotNull}, {@code @CellPhone}...). */
  @ServerExceptionMapper
  public Response mapValidation(ConstraintViolationException exception, UriInfo uriInfo) {
    List<FieldError> details = exception.getConstraintViolations().stream()
          .map(violation -> new FieldError(fieldName(violation), violation.getMessage()))
          .sorted(Comparator.comparing(FieldError::field))
          .toList();
    return respond(CommonErrorCode.VALIDATION_ERROR, details, uriInfo);
  }

  /** Petición sin token a un endpoint protegido. */
  @ServerExceptionMapper
  public Response mapUnauthorized(UnauthorizedException exception, UriInfo uriInfo) {
    return respond(CommonErrorCode.UNAUTHORIZED, List.of(), uriInfo);
  }

  /** Token vencido, mal firmado o con formato inválido. */
  @ServerExceptionMapper
  public Response mapAuthenticationFailed(AuthenticationFailedException exception, UriInfo uriInfo) {
    return respond(CommonErrorCode.UNAUTHORIZED, List.of(), uriInfo);
  }

  /** Token válido pero sin el rol que exige {@code @RolesAllowed}. */
  @ServerExceptionMapper
  public Response mapForbidden(ForbiddenException exception, UriInfo uriInfo) {
    return respond(CommonErrorCode.FORBIDDEN, List.of(), uriInfo);
  }

  /** Errores propios de JAX-RS: ruta inexistente, método no permitido, JSON mal formado. */
  @ServerExceptionMapper
  public Response mapWebApplication(WebApplicationException exception, UriInfo uriInfo) {
    int status = exception.getResponse().getStatus();
    if (status >= 500) {
      return mapUnexpected(exception, uriInfo);
    }
    return respond(fromHttpStatus(status), List.of(), uriInfo);
  }

  /** Cualquier error no previsto: se registra completo y al cliente solo se le da un mensaje genérico. */
  @ServerExceptionMapper
  public Response mapUnexpected(Exception exception, UriInfo uriInfo) {
    LOG.errorf(exception, "Error no controlado en %s", RequestPaths.of(uriInfo));
    return respond(CommonErrorCode.INTERNAL_ERROR, List.of(), uriInfo);
  }

  private static Response respond(ErrorCode errorCode, List<FieldError> details, UriInfo uriInfo) {
    return Response.status(errorCode.httpStatus())
          .type(MediaType.APPLICATION_JSON)
          .entity(ErrorResponse.of(errorCode, details, RequestPaths.of(uriInfo)))
          .build();
  }

  /** Traduce los 4xx de JAX-RS a códigos estables. Los no listados se tratan como petición mal formada. */
  private static ErrorCode fromHttpStatus(int status) {
    return switch (status) {
      case 401 -> CommonErrorCode.UNAUTHORIZED;
      case 403 -> CommonErrorCode.FORBIDDEN;
      case 404 -> CommonErrorCode.RESOURCE_NOT_FOUND;
      case 405 -> CommonErrorCode.METHOD_NOT_ALLOWED;
      case 415 -> CommonErrorCode.UNSUPPORTED_MEDIA_TYPE;
      default -> CommonErrorCode.MALFORMED_REQUEST;
    };
  }

  /** {@code "create.request.guestPhone"} → {@code "guestPhone"}. */
  private static String fieldName(ConstraintViolation<?> violation) {
    String path = violation.getPropertyPath().toString();
    return path.substring(path.lastIndexOf('.') + 1);
  }
}