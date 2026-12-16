package fl.code.modules.auth.service.impl;

import fl.code.modules.auth.dtos.request.LoginRequest;
import fl.code.modules.auth.dtos.response.TokenResponse;
import fl.code.modules.auth.mapper.AuthMapper;
import fl.code.shared.segurity.PasswordHasher;
import fl.code.modules.auth.segurity.TokenService;
import fl.code.modules.auth.service.IAuthService;
import fl.code.modules.users.model.User;
import fl.code.modules.users.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotAuthorizedException;

import java.time.OffsetDateTime;

@ApplicationScoped
public class AuthService implements IAuthService{

  private static final String INVALID = "Usuario o contraseña incorrectos";
  private static final String BEARER = "Bearer";

  private final UserRepository repo;
  private final PasswordHasher hasher;
  private final TokenService tokens;
  private final AuthMapper mapper;

  public AuthService(UserRepository repo, PasswordHasher hasher,
                     TokenService tokens, AuthMapper mapper) {
    this.repo = repo;
    this.hasher = hasher;
    this.tokens = tokens;
    this.mapper = mapper;
  }

  @Transactional
  public TokenResponse login(LoginRequest req) {
    User user = repo.findByUserEmail(req.mail().trim().toLowerCase())
          .orElseThrow(AuthService::credencialesInvalidas);

    if (!Boolean.TRUE.equals(user.getActive())) {
      throw credencialesInvalidas();
    }
    if (!hasher.matches(req.password(), user.getPasswordHash())) {
      throw credencialesInvalidas();
    }

    user.setLastAccess(OffsetDateTime.now());
    return emitirToken(user);
  }

  public TokenResponse emitirToken(User user) {
    return mapper.toTokenResponse(tokens.generate(user));
  }

  private static NotAuthorizedException credencialesInvalidas() {
    return new NotAuthorizedException(INVALID, BEARER);
  }
}