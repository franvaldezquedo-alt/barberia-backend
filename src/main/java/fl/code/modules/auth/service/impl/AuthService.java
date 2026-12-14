package fl.code.modules.auth.service.impl;

import fl.code.modules.auth.dtos.request.LoginRequest;
import fl.code.modules.auth.dtos.response.TokenResponse;
import fl.code.modules.auth.mapper.AuthMapper;
import fl.code.modules.auth.segurity.PasswordHasher;
import fl.code.modules.auth.segurity.TokenService;
import fl.code.modules.auth.service.IAuthService;
import fl.code.modules.users.dtos.RegisterClientRequest;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.Role;
import fl.code.modules.users.model.User;
import fl.code.modules.users.repository.UserRepository;
import fl.code.modules.users.service.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotAuthorizedException;

import java.time.OffsetDateTime;

@ApplicationScoped
public class AuthService implements IAuthService{

  private static final String INVALID = "Usuario o contraseña incorrectos";
  private static final String BLOCKED = "Cuenta bloqueada temporalmente";
  private static final String BEARER = "Bearer";

  private final UserRepository repo;
  private final UserService userService;
  private final PasswordHasher hasher;
  private final TokenService tokens;
  private final LoginAttemptPolicy attempts;
  private final AuthMapper mapper;

  public AuthService(UserRepository repo, UserService userService, PasswordHasher hasher,
                     TokenService tokens, LoginAttemptPolicy attempts, AuthMapper mapper) {
    this.repo = repo;
    this.userService = userService;
    this.hasher = hasher;
    this.tokens = tokens;
    this.attempts = attempts;
    this.mapper = mapper;
  }

  @Transactional(dontRollbackOn = NotAuthorizedException.class)
  public TokenResponse login(LoginRequest req) {
    User user = repo.findByUserEmail(req.email().trim().toLowerCase())
          .orElseThrow(AuthService::credencialesInvalidas);

    OffsetDateTime now = OffsetDateTime.now();

    if (!Boolean.TRUE.equals(user.getActive())) {
      throw credencialesInvalidas();
    }
    if (attempts.estaBloqueado(user, now)) {
      throw new NotAuthorizedException(BLOCKED, BEARER);
    }
    if (!hasher.matches(req.password(), user.getPasswordHash())) {
      attempts.registrarFallo(user, now);
      throw credencialesInvalidas();
    }

    attempts.registrarExito(user, now);
    return emitirToken(user);
  }

  @Transactional
  public TokenResponse registerClient(RegisterClientRequest req) {
    NewUser cmd = new NewUser(req.phone(), req.mail(), req.password(), req.name(), Role.CLIENTE, null);
    User user = userService.register(cmd);
    return emitirToken(user);
  }

  public TokenResponse emitirToken(User user) {
    return mapper.toTokenResponse(user, tokens.generate(user), tokens.expiresInSeconds());
  }

  private static NotAuthorizedException credencialesInvalidas() {
    return new NotAuthorizedException(INVALID, BEARER);
  }
}