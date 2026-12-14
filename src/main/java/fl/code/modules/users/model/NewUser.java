package fl.code.modules.users.model;

public record NewUser(
      String username,
      String mail,
      String password,
      String name,
      String role,
      Long barberiaId
) {
  public NewUser {
    username = lower(username);
    mail = lower(mail);
    name = name == null ? null : name.trim();
    role = role == null ? null : role.trim().toUpperCase();
  }

  private static String lower(String s) {
    return s == null ? null : s.trim().toLowerCase();
  }
}