package fl.code.modules.users.mapper;

import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.roles.model.Role;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.User;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.OffsetDateTime;

@ApplicationScoped
public class UserMapper {

  public User toEntity(NewUser cmd, Role role, String passwordHash, OffsetDateTime now) {
    return User.builder()
          .barbershopId(cmd.barbershopId())
          .phone(cmd.phone())
          .mail(cmd.mail())
          .name(cmd.name())
          .role(role)
          .passwordHash(passwordHash)
          .active(true)
          .createdAt(now)
          .updatedAt(now)
          .build();
  }

  public UserResponse toResponse(User u) {
    return UserResponse.builder()
          .id(u.getId())
          .phone(u.getPhone())
          .mail(u.getMail())
          .name(u.getName())
          .role(u.getRole().getCode())
          .active(u.isActive())
          .build();
  }
}
