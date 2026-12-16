package fl.code.modules.users.model;

import lombok.Builder;

@Builder
public record NewUser(
      String phone,
      String mail,
      String password,
      String name,
      String role,
      Long barberiaId
) {
  public NewUser {
    phone = normalize(phone);
    mail = normalize(mail);
    name = name == null ? null : name.trim();
    role = role == null ? null : role.trim().toUpperCase();
  }

  private static String normalize(String value) {
    return value == null ? null : value.trim().toLowerCase();
  }
}
