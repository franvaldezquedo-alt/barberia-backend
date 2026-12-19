package fl.code.modules.users.application.impl;

import fl.code.modules.roles.domain.RoleCode;
import fl.code.modules.users.api.dto.request.RegisterClientRequest;
import fl.code.modules.users.api.dto.response.UserResponse;
import fl.code.modules.users.application.ClientRegistrationService;
import fl.code.modules.users.application.command.NewUserCommand;
import fl.code.modules.users.application.mapper.UserMapper;
import fl.code.modules.users.domain.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

/** Implementación de {@link ClientRegistrationService}. */
@ApplicationScoped
public class DefaultClientRegistrationService implements ClientRegistrationService {

  private final UserCreator userCreator;
  private final UserMapper userMapper;

  public DefaultClientRegistrationService(UserCreator userCreator, UserMapper userMapper) {
    this.userCreator = userCreator;
    this.userMapper = userMapper;
  }

  @Override
  @Transactional
  public UserResponse register(RegisterClientRequest request) {
    User client = userCreator.create(new NewUserCommand(
          RoleCode.CLIENT,
          null,
          request.phone(),
          request.mail(),
          request.name(),
          request.password()));
    return userMapper.toResponse(client);
  }
}