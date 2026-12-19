package fl.code.modules.users.application.impl;

import fl.code.modules.roles.application.RoleProvider;
import fl.code.modules.roles.domain.Role;
import fl.code.modules.users.application.command.NewUserCommand;
import fl.code.modules.users.domain.User;
import fl.code.modules.users.domain.UserErrorCode;
import fl.code.modules.users.domain.UserRules;
import fl.code.modules.users.infrastructure.UserRepository;
import fl.code.shared.error.BusinessException;
import fl.code.shared.security.PasswordHasher;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Pasos comunes para crear cualquier usuario.
 *
 * <p>Es package-private: solo lo usan los servicios de este paquete. No abre transacción,
 * porque la definen los casos de uso que lo llaman.
 *
 * <p>El orden de los pasos importa: primero lo barato (reglas, rol, duplicados)
 * y al final el hash, que con BCrypt tarda unos 250 ms.
 */
@ApplicationScoped
class UserCreator {

  private final UserRepository userRepository;
  private final RoleProvider roleProvider;
  private final PasswordHasher passwordHasher;
  private final Clock clock;

  UserCreator(UserRepository userRepository, RoleProvider roleProvider,
              PasswordHasher passwordHasher, Clock clock) {
    this.userRepository = userRepository;
    this.roleProvider = roleProvider;
    this.passwordHasher = passwordHasher;
    this.clock = clock;
  }

  User create(NewUserCommand command) {
    UserRules.requireValidBarbershopAssignment(command.roleCode(), command.barbershopId());
    Role role = roleProvider.getActiveRole(command.roleCode());

    if (userRepository.existsByPhoneOrMail(command.phone(), command.mail())) {
      throw new BusinessException(UserErrorCode.USER_ALREADY_EXISTS);
    }

    User user = User.create(
          role,
          command.barbershopId(),
          command.phone(),
          command.mail(),
          command.name(),
          passwordHasher.hash(command.rawPassword()),
          OffsetDateTime.now(clock));

    userRepository.insert(user);
    return user;
  }
}