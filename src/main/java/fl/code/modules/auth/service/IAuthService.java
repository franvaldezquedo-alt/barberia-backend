package fl.code.modules.auth.service;

import fl.code.modules.auth.dtos.request.LoginRequest;
import fl.code.modules.auth.dtos.response.TokenResponse;
import fl.code.modules.users.dtos.RegisterClientRequest;
import fl.code.modules.users.model.User;

public interface IAuthService {
  TokenResponse login(LoginRequest req);
  TokenResponse registerClient(RegisterClientRequest req);
  TokenResponse emitirToken(User user);
}
