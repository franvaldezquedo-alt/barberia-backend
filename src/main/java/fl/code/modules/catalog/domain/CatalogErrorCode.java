package fl.code.modules.catalog.domain;

import fl.code.shared.error.ErrorCode;

/** Errores propios del catálogo de servicios. */
public enum CatalogErrorCode implements ErrorCode {

  /** El servicio no existe, está inactivo o pertenece a otra barbería. */
  SERVICE_NOT_FOUND(404, "Servicio no encontrado en esta barbería");

  private final int httpStatus;
  private final String message;

  CatalogErrorCode(int httpStatus, String message) {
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