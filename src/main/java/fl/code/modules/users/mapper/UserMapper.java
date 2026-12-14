package fl.code.modules.users.mapper;

import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.OffsetDateTime;

@ApplicationScoped
public class UserMapper {
  public User toEntity(NewUser cmd, String passwordHash, OffsetDateTime now) {
    User u = new User();
    u.setBarberId(cmd.barberiaId());
    u.setUser(cmd.username());
    u.setMail(cmd.mail());
    u.setName(cmd.name());
    u.setRole(cmd.role());
    u.setPasswordHash(passwordHash);
    u.setActive(true);
    u.setFailedAttempts((short) 0);
    u.setCreatedAt(now);
    u.setUpdatedAt(now);
    return u;
  }

  public UserResponse toResponse(User u) {
    return new UserResponse(u.getId(), u.getUser(), u.getMail(), u.getName(), u.getRole(), u.getActive());
  }
}
