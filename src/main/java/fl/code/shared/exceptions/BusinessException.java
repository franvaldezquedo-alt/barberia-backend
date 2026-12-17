package fl.code.shared.exceptions;

import fl.code.shared.error.ErrorCode;

public class BusinessException extends RuntimeException {

  private final ErrorCode code;

  public BusinessException(ErrorCode code) {
    super(code.message());
    this.code = code;
  }

  public ErrorCode code() { return code; }
}
