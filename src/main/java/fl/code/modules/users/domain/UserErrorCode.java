package fl.code.modules.users.domain;

import fl.code.shared.error.ErrorCode;

/** Errores propios del módulo de usuarios. */
public enum UserErrorCode implements ErrorCode {

  USER_ALREADY_EXISTS(409, "Teléfono o correo ya registrado"),
  USER_NOT_FOUND(404, "Usuario no encontrado"),
  BARBERSHOP_REQUIRED(400, "Este tipo de usuario necesita una barbería"),
  BARBERSHOP_NOT_ALLOWED(400, "Este tipo de usuario no debe tener una barbería"),

  /** La barbería indicada no existe; se detecta por la clave foránea al insertar. */
  BARBERSHOP_NOT_FOUND(404, "Barbería no encontrada"),

  /** El barbero no existe, está inactivo o trabaja en otra barbería. */
  BARBER_NOT_FOUND(404, "Barbero no encontrado en esta barbería");

  private final int httpStatus;
  private final String message;

  UserErrorCode(int httpStatus, String message) {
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