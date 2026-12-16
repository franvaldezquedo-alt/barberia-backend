package fl.code.modules.users.service.impl;

import fl.code.modules.auth.dtos.request.ChangePasswordRequest;
import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.shared.segurity.PasswordHasher;

import fl.code.modules.users.mapper.UserMapper;
import fl.code.modules.users.dtos.CreateAdminBarbershopRequest;
import fl.code.modules.users.dtos.CreateBarberRequest;
import fl.code.modules.users.dtos.RegisterClientRequest;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.roles.model.Role;
import fl.code.modules.users.model.User;
import fl.code.modules.roles.repository.RoleRepository;
import fl.code.modules.users.repository.UserRepository;
import fl.code.modules.users.service.IUserService;
import fl.code.modules.users.validations.UserRulesValidator;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.time.OffsetDateTime;

@ApplicationScoped
public class UserService implements IUserService {

  private static final Logger LOG = Logger.getLogger(UserService.class);

  private final UserRepository repo;
  private final RoleRepository roleRepo;
  private final PasswordHasher hasher;
  private final UserRulesValidator validator;
  private final UserMapper mapper;

  public UserService(UserRepository repo, RoleRepository roleRepo, PasswordHasher hasher,
                     UserRulesValidator validator, UserMapper mapper) {
    this.repo = repo;
    this.roleRepo = roleRepo;
    this.hasher = hasher;
    this.validator = validator;
    this.mapper = mapper;
  }

  /** Punto único de creación para los distintos tipos de usuario. */
  @Transactional
  public User register(NewUser cmd) {
    Role role = roleRepo.findByCode(cmd.role()).orElse(null);
    if (role == null) {
      LOG.errorf("No se puede registrar el usuario: no existe el rol '%s' en la tabla role", cmd.role());
      throw new InternalServerErrorException("No existe el rol configurado: " + cmd.role());
    }
    if (!role.isActive()) {
      LOG.warnf("No se puede registrar el usuario: el rol '%s' está inactivo", cmd.role());
      throw new BadRequestException("El rol está inactivo: " + cmd.role());
    }
    validator.validate(cmd, role);

    if (repo.existsByPhoneOrMail(cmd.phone(), cmd.mail())) {
      throw new ClientErrorException("Teléfono o correo ya registrado", Response.Status.CONFLICT);
    }

    User user = mapper.toEntity(cmd, role, hasher.hash(cmd.password()), OffsetDateTime.now());
    repo.persist(user);
    return user;
  }

  @Transactional
  public UserResponse registerClient(RegisterClientRequest req) {
    NewUser cmd = NewUser.builder()
          .phone(req.phone())
          .mail(req.mail())
          .password(req.password())
          .name(req.name())
          .role("CLIENT")
          .build();
    return mapper.toResponse(register(cmd));
  }

  @Transactional
  public UserResponse createAdminBarber(CreateAdminBarbershopRequest req) {
    NewUser cmd = NewUser.builder()
          .phone(req.username())
          .mail(req.mail())
          .password(req.password())
          .name(req.name())
          .role("ADMIN_BARBERSHOP")
          .barberiaId(req.barberId())
          .build();
    return mapper.toResponse(register(cmd));
  }

  @Transactional
  public UserResponse createBarber(CreateBarberRequest req, Long barberiaId) {
    NewUser cmd = NewUser.builder()
          .phone(req.username())
          .mail(req.mail())
          .password(req.password())
          .name(req.name())
          .role("BARBER")
          .barberiaId(barberiaId)
          .build();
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