package fl.code.shared.response;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(int status, String message, ErrorBody error, Instant timestamp, String path) {

  public record ErrorBody(String code, List<FieldError> details) {}

  public record FieldError(String field, String message) {}

  public static ErrorResponse of(int status, String code, String message,
                                 List<FieldError> details, String path) {
    return new ErrorResponse(status, message, new ErrorBody(code, details), Instant.now(), path);
  }
}