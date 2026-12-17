package fl.code.modules.users.service.impl;

import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.roles.model.RoleCode;
import fl.code.modules.users.dtos.CreateAdminBarbershopRequest;
import fl.code.modules.users.dtos.CreateBarberRequest;
import fl.code.modules.users.model.NewUser;
import jakarta.enterprise.context.ApplicationScoped;

/** Alta del personal de una barbería. */
@ApplicationScoped
public class StaffService {

  private final UserCreator creator;

  public StaffService(UserCreator creator) {
    this.creator = creator;
  }


  public UserResponse createAdmin(CreateAdminBarbershopRequest req) {
    return creator.create(NewUser.builder()
          .phone(req.phone())
          .mail(req.mail())
          .password(req.password())
          .name(req.name())
          .role(RoleCode.ADMIN_BARBERSHOP)
          .barbershopId(req.barbershopId())
          .build());
  }

  public UserResponse createBarber(CreateBarberRequest req, Long barbershopId) {
    return creator.create(NewUser.builder()
          .phone(req.phone())
          .mail(req.mail())
          .password(req.password())
          .name(req.name())
          .role(RoleCode.BARBER)
          .barbershopId(barbershopId)
          .build());
  }
}
