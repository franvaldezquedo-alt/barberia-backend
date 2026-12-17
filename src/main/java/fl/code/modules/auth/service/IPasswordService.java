package fl.code.modules.auth.service;

import fl.code.modules.auth.dtos.request.ChangePasswordRequest;

public interface IPasswordService {
  void change(Long userId, ChangePasswordRequest req);

}
