package fl.code.modules.auth.service;

import fl.code.modules.auth.dtos.request.LoginRequest;
import fl.code.modules.auth.dtos.response.TokenResponse;
import fl.code.modules.users.model.User;

public interface IAuthService {
  TokenResponse login(LoginRequest req);
  TokenResponse refresh(String refreshToken);
  void logout(String refreshToken);

}
