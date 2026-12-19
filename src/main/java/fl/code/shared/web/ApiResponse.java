package fl.code.shared.web;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.time.Instant;

/**
 * Envoltorio único para todas las respuestas exitosas de la API.
 *
 * @param status    código HTTP, repetido en el cuerpo para que el front no dependa de los headers
 * @param message   texto legible para mostrar o registrar
 * @param data      contenido; {@code null} cuando la operación no devuelve datos
 * @param timestamp momento en que se generó la respuesta (UTC)
 * @param path      ruta solicitada, sin query string
 * @param <T>       tipo del contenido
 */
public record ApiResponse<T>(int status, String message, T data, Instant timestamp, String path) {

  /** 200 OK con datos. */
  public static <T> Response ok(String message, T data, UriInfo uriInfo) {
    return build(Response.Status.OK, message, data, uriInfo);
  }

  /** 200 OK sin datos, para operaciones como cerrar sesión o cambiar contraseña. */
  public static Response ok(String message, UriInfo uriInfo) {
    return build(Response.Status.OK, message, null, uriInfo);
  }

  /** 201 Created con el recurso creado. */
  public static <T> Response created(String message, T data, UriInfo uriInfo) {
    return build(Response.Status.CREATED, message, data, uriInfo);
  }

  private static <T> Response build(Response.Status status, String message, T data, UriInfo uriInfo) {
    ApiResponse<T> body = new ApiResponse<>(
          status.getStatusCode(), message, data, Instant.now(), RequestPaths.of(uriInfo));
    return Response.status(status)
          .type(MediaType.APPLICATION_JSON)
          .entity(body)
          .build();
  }
}