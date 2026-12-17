package fl.code.modules.barbershop.service;

import fl.code.modules.auth.dtos.response.UserResponse;
import fl.code.modules.barbershop.dtos.request.CreateBarbershopRequest;
import fl.code.modules.barbershop.dtos.response.BarbershopCreatedResponse;
import fl.code.modules.barbershop.dtos.response.BarbershopResponse;
import fl.code.modules.barbershop.mapper.BarbershopMapper;
import fl.code.modules.barbershop.model.Barbershop;
import fl.code.modules.barbershop.repository.BarbershopRepository;
import fl.code.shared.error.ErrorCode;
import fl.code.shared.exceptions.BusinessException;
import fl.code.modules.users.dtos.CreateAdminBarbershopRequest;
import fl.code.modules.users.service.impl.StaffService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class BarbershopService {

  private final BarbershopRepository repo;
  private final StaffService staff;
  private final BarbershopMapper mapper;

  public BarbershopService(BarbershopRepository repo, StaffService staff, BarbershopMapper mapper) {
    this.repo = repo;
    this.staff = staff;
    this.mapper = mapper;
  }

  /** Barbería y admin en una sola transacción: si falla el admin, no queda una barbería huérfana. */
  @Transactional
  public BarbershopCreatedResponse create(CreateBarbershopRequest req) {
    Barbershop barbershop = mapper.toEntity(req, OffsetDateTime.now());
    repo.persist(barbershop);   // IDENTITY: el id queda disponible de inmediato

    UserResponse admin = staff.createAdmin(new CreateAdminBarbershopRequest(
          req.phone(), req.mail(), req.temporalPassword(), req.nameOwner(), barbershop.getId()));

    return new BarbershopCreatedResponse(mapper.toResponse(barbershop), admin);
  }

  public List<BarbershopResponse> findActive() {
    return repo.findActive().stream()
          .map(mapper::toResponse)
          .toList();
  }

  public BarbershopResponse findActiveById(Long id) {
    Barbershop barbershop = repo.findActiveById(id)
          .orElseThrow(() -> new BusinessException(ErrorCode.BARBERSHOP_NOT_FOUND));
    return mapper.toResponse(barbershop);
  }
}
