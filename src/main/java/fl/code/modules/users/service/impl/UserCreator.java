package fl.code.modules.users.service.impl;

import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.roles.model.Role;
import fl.code.modules.roles.service.RoleProvider;
import fl.code.modules.users.mapper.UserMapper;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.User;
import fl.code.modules.users.repository.UserRepository;
import fl.code.modules.users.validations.UserRulesValidator;
import fl.code.shared.exceptions.BusinessException;
import fl.code.shared.error.ErrorCode;
import fl.code.shared.segurity.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;

/** Núcleo común de creación. Package-private: nadie de fuera puede elegir un rol arbitrario. */
@ApplicationScoped
class UserCreator {

  private final UserRepository repo;
  private final RoleProvider roles;
  private final UserRulesValidator validator;
  private final PasswordHasher hasher;
  private final UserMapper mapper;

  UserCreator(UserRepository repo, RoleProvider roles, UserRulesValidator validator,
              PasswordHasher hasher, UserMapper mapper) {
    this.repo = repo;
    this.roles = roles;
    this.validator = validator;
    this.hasher = hasher;
    this.mapper = mapper;
  }

  @Transactional
  public UserResponse create(NewUser cmd) {
    validator.validate(cmd);
    Role role = roles.getActive(cmd.role());

    if (repo.existsByPhoneOrMail(cmd.phone(), cmd.mail())) {
      throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
    }

    User user = mapper.toEntity(cmd, role, hasher.hash(cmd.password()), OffsetDateTime.now());
    repo.insert(user);
    return mapper.toResponse(user);
  }
}
