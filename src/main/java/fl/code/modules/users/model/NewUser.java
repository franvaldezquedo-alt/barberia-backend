package fl.code.modules.users.model;

import fl.code.modules.roles.model.RoleCode;
import lombok.Builder;

/** Comando interno para crear cualquier tipo de usuario, con los datos ya normalizados. */
@Builder
public record NewUser(
      String phone,
      String mail,
      String password,
      String name,
      RoleCode role,
      Long barbershopId
) {
  public NewUser {
    phone = trim(phone);
    mail = normalizeMail(mail);
    name = trim(name);
  }

  public static String normalizeMail(String mail) {
    return mail == null ? null : mail.trim().toLowerCase();
  }

  private static String trim(String value) {
    return value == null ? null : value.trim();
  }
}
