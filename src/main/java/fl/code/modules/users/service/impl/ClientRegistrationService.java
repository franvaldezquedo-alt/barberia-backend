package fl.code.modules.users.service.impl;

import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.roles.model.RoleCode;
import fl.code.modules.users.dtos.RegisterClientRequest;
import fl.code.modules.users.model.NewUser;
import jakarta.enterprise.context.ApplicationScoped;

/** El cliente se registra solo. */
@ApplicationScoped
public class ClientRegistrationService {

  private final UserCreator creator;

  public ClientRegistrationService(UserCreator creator) {
    this.creator = creator;
  }

  public UserResponse register(RegisterClientRequest req) {
    return creator.create(NewUser.builder()
          .phone(req.phone())
          .mail(req.mail())
          .password(req.password())
          .name(req.name())
          .role(RoleCode.CLIENT)
          .build());
  }
}
