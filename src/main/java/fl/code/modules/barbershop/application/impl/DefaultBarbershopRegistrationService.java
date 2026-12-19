package fl.code.modules.barbershop.application.impl;

import fl.code.modules.barbershop.api.dto.request.CreateBarbershopRequest;
import fl.code.modules.barbershop.api.dto.response.BarbershopCreatedResponse;
import fl.code.modules.barbershop.application.BarbershopRegistrationService;
import fl.code.modules.barbershop.application.mapper.BarbershopMapper;
import fl.code.modules.barbershop.domain.Barbershop;
import fl.code.modules.barbershop.infrastructure.BarbershopRepository;
import fl.code.modules.users.api.dto.response.UserResponse;
import fl.code.modules.users.application.StaffService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Implementación de {@link BarbershopRegistrationService}.
 *
 * <p>La transacción se abre aquí y {@link StaffService} se une a ella. Así la barbería
 * y su admin se guardan juntos o no se guarda ninguno.
 */
@ApplicationScoped
public class DefaultBarbershopRegistrationService implements BarbershopRegistrationService {

  private final BarbershopRepository barbershopRepository;
  private final StaffService staffService;
  private final BarbershopMapper barbershopMapper;
  private final Clock clock;

  public DefaultBarbershopRegistrationService(BarbershopRepository barbershopRepository,
                                              StaffService staffService,
                                              BarbershopMapper barbershopMapper,
                                              Clock clock) {
    this.barbershopRepository = barbershopRepository;
    this.staffService = staffService;
    this.barbershopMapper = barbershopMapper;
    this.clock = clock;
  }

  @Override
  @Transactional
  public BarbershopCreatedResponse register(CreateBarbershopRequest request) {
    Barbershop barbershop = Barbershop.register(
          request.nameBarbershop(), request.phone(), OffsetDateTime.now(clock));

    // Con IDENTITY, Hibernate ejecuta el INSERT en persist() y el id queda disponible de inmediato.
    barbershopRepository.persist(barbershop);

    UserResponse admin = staffService.createBarbershopAdmin(request.toOwner(), barbershop.getId());
    return new BarbershopCreatedResponse(barbershopMapper.toResponse(barbershop), admin);
  }
}