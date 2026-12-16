package fl.code.modules.barbershop.service;

import fl.code.modules.barbershop.dtos.request.CreateBarberiaRequest;
import fl.code.modules.barbershop.dtos.response.BarberiaCreadaResponse;
import fl.code.modules.barbershop.mapper.BarberiaMapper;
import fl.code.modules.barbershop.model.Barbershop;
import fl.code.modules.barbershop.repository.BarberiaRepository;
import fl.code.modules.users.model.NewUser;
import fl.code.modules.users.model.User;
import fl.code.modules.users.service.impl.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.OffsetDateTime;

@ApplicationScoped
public class BarberiaService {

  private final BarberiaRepository barberRepo;
  private final UserService userService;
  private final BarberiaMapper mapper;

  public BarberiaService(BarberiaRepository barberRepo, UserService userService, BarberiaMapper mapper) {
    this.barberRepo = barberRepo;
    this.userService = userService;
    this.mapper = mapper;
  }

  /**
   * Crea la barbería (PENDIENTE) y su ADMIN_BARBERSHOP en una sola transacción.
   * Si el admin falla (p. ej. correo ya registrado), la barbería tampoco se guarda.
   */
  @Transactional
  public BarberiaCreadaResponse crear(CreateBarberiaRequest req) {
    OffsetDateTime now = OffsetDateTime.now();

    // 1. Barbería mínima
    Barbershop barber = mapper.toEntity(req, now);
    barberRepo.persist(barber);   // IDENTITY: el id queda disponible de inmediato

    // 2. Admin de la barbería
    //    UserService.register valida reglas, revisa duplicados y hashea la clave temporal con BCrypt
    NewUser adminCmd = NewUser.builder()
          .phone(req.phone())
          .mail(req.mail())
          .password(req.temporalPassword())
          .name(req.nameOwner())
          .role("ADMIN_BARBERSHOP")
          .barberiaId(barber.getIdBarbershop())
          .build();
    User admin = userService.register(adminCmd);

    return mapper.toCreadaResponse(barber, admin);
  }
}