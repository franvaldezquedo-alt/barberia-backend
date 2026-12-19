package fl.code.modules.users.application.impl;

import fl.code.modules.roles.domain.RoleCode;
import fl.code.modules.users.api.dto.response.BarberSummaryResponse;
import fl.code.modules.users.api.dto.response.UserResponse;
import fl.code.modules.users.application.StaffService;
import fl.code.modules.users.application.command.NewStaffMember;
import fl.code.modules.users.application.command.NewUserCommand;
import fl.code.modules.users.application.mapper.UserMapper;
import fl.code.modules.users.infrastructure.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;

/**
 * Implementación de {@link StaffService}.
 *
 * <p>Las altas usan {@code @Transactional} (REQUIRED por defecto): si las llama
 * {@code barbershop} dentro de su transacción, se unen a ella, y si falla el admin,
 * tampoco se guarda la barbería.
 */
@ApplicationScoped
public class DefaultStaffService implements StaffService {

  private final UserCreator userCreator;
  private final UserRepository userRepository;
  private final UserMapper userMapper;

  public DefaultStaffService(UserCreator userCreator, UserRepository userRepository, UserMapper userMapper) {
    this.userCreator = userCreator;
    this.userRepository = userRepository;
    this.userMapper = userMapper;
  }

  @Override
  @Transactional
  public UserResponse createBarbershopAdmin(NewStaffMember member, Long barbershopId) {
    return userMapper.toResponse(userCreator.create(
          NewUserCommand.forStaff(RoleCode.ADMIN_BARBERSHOP, member, barbershopId)));
  }

  @Override
  @Transactional
  public UserResponse createBarber(NewStaffMember member, Long barbershopId) {
    return userMapper.toResponse(userCreator.create(
          NewUserCommand.forStaff(RoleCode.BARBER, member, barbershopId)));
  }

  @Override
  public List<BarberSummaryResponse> findActiveBarbers(Long barbershopId) {
    return userRepository.findActiveByBarbershopIdAndRole(barbershopId, RoleCode.BARBER).stream()
          .map(userMapper::toBarberSummary)
          .toList();
  }
}