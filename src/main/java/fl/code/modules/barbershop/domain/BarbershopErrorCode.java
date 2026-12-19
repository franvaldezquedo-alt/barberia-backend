package fl.code.modules.barbershop.domain;

import fl.code.shared.error.ErrorCode;

/** Errores propios del módulo de barberías. */
public enum BarbershopErrorCode implements ErrorCode {

  BARBERSHOP_NOT_FOUND(404, "Barbería no encontrada"),

  /** Existe, pero todavía no está configurada o fue suspendida. */
  BARBERSHOP_INACTIVE(409, "La barbería no está disponible para reservas");

  private final int httpStatus;
  private final String message;

  BarbershopErrorCode(int httpStatus, String message) {
    this.httpStatus = httpStatus;
    this.message = message;
  }

  @Override
  public int httpStatus() {
    return httpStatus;
  }

  @Override
  public String message() {
    return message;
  }
}