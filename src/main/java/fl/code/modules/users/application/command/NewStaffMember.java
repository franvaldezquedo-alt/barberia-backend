package fl.code.modules.users.application.command;

/**
 * Datos para dar de alta a un miembro del personal (admin o barbero).
 *
 * <p>Es el contrato que usan otros módulos. Por ejemplo, {@code barbershop} lo construye al
 * crear una barbería, sin depender de los DTOs HTTP de este módulo.
 *
 * @param name        nombre visible
 * @param phone       celular
 * @param mail        correo, se normaliza al crear el usuario
 * @param rawPassword contraseña en texto plano; se convierte a hash antes de guardarla
 */
public record NewStaffMember(String name, String phone, String mail, String rawPassword) {

  /** Oculta la contraseña para que nunca termine en un log. */
  @Override
  public String toString() {
    return "NewStaffMember[name=%s, phone=%s, mail=%s, rawPassword=***]".formatted(name, phone, mail);
  }
}