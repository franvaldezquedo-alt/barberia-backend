package fl.code.shared.error;

/**
 * Contrato de un error de negocio expuesto por la API.
 *
 * <p>Cada módulo define su propio {@code enum} que implementa esta interfaz
 * (por ejemplo {@code AppointmentErrorCode}). Así, agregar un error nuevo no obliga
 * a modificar {@code shared} (principio abierto/cerrado) y cada módulo es dueño de sus errores.
 *
 * <p>El front debe decidir por {@link #name()}, nunca por {@link #message()}:
 * el mensaje puede cambiar de redacción sin aviso, el nombre no.
 */
public interface ErrorCode {

  /**
   * Identificador estable del error, por ejemplo {@code APPOINTMENT_SLOT_UNAVAILABLE}.
   * Los {@code enum} ya lo implementan con su propio {@code name()}.
   */
  String name();

  /** Código HTTP con el que se responde al cliente. */
  int httpStatus();

  /** Mensaje en español listo para mostrar al usuario final. */
  String message();
}