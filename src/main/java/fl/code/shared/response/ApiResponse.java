package fl.code.shared.response;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.time.Instant;

public record ApiResponse<T>(int status, String message, T data, Instant timestamp, String path) {

  public static <T> Response ok(String message, T data, UriInfo uri) {
    return build(200, message, data, uri);
  }

  public static <T> Response created(String message, T data, UriInfo uri) {
    return build(201, message, data, uri);
  }

  private static <T> Response build(int status, String message, T data, UriInfo uri) {
    String path = uri.getRequestUri().getPath();
    return Response.status(status)
          .type(MediaType.APPLICATION_JSON)
          .entity(new ApiResponse<>(status, message, data, Instant.now(), path))
          .build();
  }



}