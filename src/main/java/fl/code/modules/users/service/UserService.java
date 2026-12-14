package fl.code.modules.users.service;

import fl.code.modules.auth.dtos.request.ChangePasswordRequest;
import fl.code.modules.auth.dtos.request.CreateUserRequest;
import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.auth.segurity.PasswordHasher;

import fl.code.modules.users.mapper.UserMapper;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.User;
import fl.code.modules.users.repository.UserRepository;
import fl.code.modules.users.validations.UserRulesValidator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

import java.time.OffsetDateTime;

@ApplicationScoped
public class UserService {

  private final UserRepository repo;
  private final PasswordHasher hasher;
  private final UserRulesValidator validator;
  private final UserMapper mapper;

  public UserService(UserRepository repo, PasswordHasher hasher,
                     UserRulesValidator validator, UserMapper mapper) {
    this.repo = repo;
    this.hasher = hasher;
    this.validator = validator;
    this.mapper = mapper;
  }

  /** Punto único de creación: lo usan el admin (createUser) y el registro público (AuthService). */
  @Transactional
  public User register(NewUser cmd) {
    validator.validate(cmd);

    if (repo.existsByUsernameOrMail(cmd.username(), cmd.mail())) {
      throw new ClientErrorException("Usuario o correo ya registrado", Response.Status.CONFLICT);
    }

    User user = mapper.toEntity(cmd, hasher.hash(cmd.password()), OffsetDateTime.now());
    repo.persist(user);
    return user;
  }

  @Transactional
  public UserResponse createUser(CreateUserRequest req, Long barberiaId) {
    NewUser cmd = new NewUser(req.username(), req.mail(), req.password(), req.name(), req.role(), barberiaId);
    return mapper.toResponse(register(cmd));
  }

  @Transactional
  public void changePassword(Long userId, ChangePasswordRequest req) {
    User user = repo.findByIdOptional(userId)
          .orElseThrow(() -> new NotFoundException("Usuario no encontrado"));

    if (!hasher.matches(req.currentPassword(), user.getPasswordHash())) {
      throw new BadRequestException("La contraseña actual no es correcta");
    }
    if (hasher.matches(req.newPassword(), user.getPasswordHash())) {
      throw new BadRequestException("La nueva contraseña debe ser distinta");
    }
    user.setPasswordHash(hasher.hash(req.newPassword()));
    user.setUpdatedAt(OffsetDateTime.now());
  }
}