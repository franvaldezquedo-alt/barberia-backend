package fl.code.modules.users.application.command;

import fl.code.modules.roles.domain.RoleCode;
import fl.code.modules.users.domain.EmailNormalizer;

import java.util.Objects;

/**
 * Comando interno para crear cualquier tipo de usuario, con los datos ya normalizados.
 *
 * <p>Solo lo construyen los servicios de este módulo. Así nadie de fuera puede crear
 * un usuario con un rol arbitrario: cada caso de uso fija el suyo.
 *
 * @param roleCode     rol a asignar
 * @param barbershopId barbería, o {@code null} si el rol no la requiere
 * @param phone        celular sin espacios
 * @param mail         correo normalizado
 * @param name         nombre sin espacios en los extremos
 * @param rawPassword  contraseña en texto plano
 */
public record NewUserCommand(
      RoleCode roleCode,
      Long barbershopId,
      String phone,
      String mail,
      String name,
      String rawPassword
) {

  public NewUserCommand {
    Objects.requireNonNull(roleCode, "roleCode");
    phone = trim(phone);
    mail = EmailNormalizer.normalize(mail);
    name = trim(name);
  }

  /** Crea el comando para un miembro del personal. */
  public static NewUserCommand forStaff(RoleCode roleCode, NewStaffMember member, Long barbershopId) {
    return new NewUserCommand(
          roleCode, barbershopId, member.phone(), member.mail(), member.name(), member.rawPassword());
  }

  /** Oculta la contraseña para que nunca termine en un log. */
  @Override
  public String toString() {
    return "NewUserCommand[roleCode=%s, barbershopId=%s, phone=%s, mail=%s, name=%s, rawPassword=***]"
          .formatted(roleCode, barbershopId, phone, mail, name);
  }

  private static String trim(String value) {
    return value == null ? null : value.trim();
  }
}