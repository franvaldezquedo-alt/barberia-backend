package fl.code.modules.users.service;

import fl.code.modules.auth.dtos.request.ChangePasswordRequest;
import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.users.dtos.CreateAdminBarbershopRequest;
import fl.code.modules.users.dtos.CreateBarberRequest;
import fl.code.modules.users.dtos.RegisterClientRequest;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.User;

public interface IUserService {
  User register(NewUser cmd);
  UserResponse registerClient(RegisterClientRequest req);
  UserResponse createAdminBarber(CreateAdminBarbershopRequest req);
  UserResponse createBarber(CreateBarberRequest req, Long barberiaId);
  void changePassword(Long userId, ChangePasswordRequest req);
}
