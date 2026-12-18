package fl.code.modules.appointment.service;

import fl.code.modules.appointment.dtos.AppointmentResponse;
import fl.code.modules.appointment.dtos.CreateAppointmentRequest;
import fl.code.modules.appointment.mapper.AppointmentMapper;
import fl.code.modules.appointment.model.Appointment;
import fl.code.modules.appointment.model.AppointmentServiceId;
import fl.code.modules.appointment.model.AppointmentServiceItem;
import fl.code.modules.appointment.model.AppointmentStatus;
import fl.code.modules.appointment.repository.AppointmentRepository;
import fl.code.modules.appointment.repository.AppointmentServiceItemRepository;
import fl.code.modules.appointment.repository.AppointmentStatusRepository;
import fl.code.modules.barbershop.model.Barbershop;
import fl.code.modules.barbershop.repository.BarbershopRepository;
import fl.code.modules.payment.repository.PaymentRepository;
import fl.code.modules.services.model.Service;
import fl.code.modules.services.repository.ServicesRepository;
import fl.code.modules.users.model.User;
import fl.code.modules.users.repository.UserRepository;
import fl.code.shared.error.ErrorCode;
import fl.code.shared.exceptions.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class AppointmentService {

  private static final ZoneId BARBERSHOP_TIME_ZONE = ZoneId.of("America/Lima");

  private final AppointmentRepository repository;
  private final AppointmentServiceItemRepository appointmentServiceRepository;
  private final AppointmentStatusRepository statusRepository;
  private final PaymentRepository paymentRepository;
  private final BarbershopRepository barbershopRepository;
  private final UserRepository userRepository;
  private final ServicesRepository servicesRepository;
  private final AppointmentMapper mapper;

  public AppointmentService(AppointmentRepository repository,
                            AppointmentServiceItemRepository appointmentServiceRepository,
                            AppointmentStatusRepository statusRepository,
                            PaymentRepository paymentRepository,
                            BarbershopRepository barbershopRepository,
                            UserRepository userRepository,
                            ServicesRepository servicesRepository,
                            AppointmentMapper mapper) {
    this.repository = repository;
    this.appointmentServiceRepository = appointmentServiceRepository;
    this.statusRepository = statusRepository;
    this.paymentRepository = paymentRepository;
    this.barbershopRepository = barbershopRepository;
    this.userRepository = userRepository;
    this.servicesRepository = servicesRepository;
    this.mapper = mapper;
  }

  @Transactional
  public AppointmentResponse create(Long barbershopId, CreateAppointmentRequest request) {
    OffsetDateTime now = OffsetDateTime.now();
    if (!request.startAt().isAfter(now)) {
      throw new BusinessException(ErrorCode.APPOINTMENT_START_IN_PAST);
    }

    Barbershop barbershop = barbershopRepository.findByIdOptional(barbershopId)
          .orElseThrow(() -> new BusinessException(ErrorCode.BARBERSHOP_NOT_FOUND));
    if (!barbershop.isActive()) {
      throw new BusinessException(ErrorCode.BARBERSHOP_INACTIVE);
    }
    User barber = userRepository.findActiveBarberForBooking(request.barberId(), barbershopId)
          .orElseThrow(() -> new BusinessException(ErrorCode.BARBER_NOT_FOUND));
    Service service = servicesRepository.findActiveByIdAndBarbershopId(request.serviceId(), barbershopId)
          .orElseThrow(() -> new BusinessException(ErrorCode.SERVICE_NOT_FOUND));
    AppointmentStatus status = statusRepository.findByCode("PENDING_PAYMENT")
          .orElseThrow(() -> new BusinessException(ErrorCode.APPOINTMENT_STATUS_NOT_FOUND));

    OffsetDateTime endAt = request.startAt().plusMinutes(service.getDurationMin());
    if (repository.existsOverlappingAppointment(request.barberId(), request.startAt(), endAt, now)) {
      throw new BusinessException(ErrorCode.APPOINTMENT_SLOT_UNAVAILABLE);
    }

    BigDecimal advancementPay = service.getPrice()
          .multiply(barbershop.getAdvancePercentage())
          .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    OffsetDateTime expiresAt = now.plusMinutes(30);
    Appointment appointment = Appointment.builder()
          .code("T" + UUID.randomUUID().toString().replace("-", "").substring(0, 19))
          .barbershopId(barbershopId)
          .barberId(barber.getId())
          .barber(barber)
          .statusId(status.getId())
          .status(status)
          .guestName(request.guestName().trim())
          .guestPhone(request.guestPhone())
          .startAt(request.startAt())
          .endAt(endAt)
          .advancementPay(advancementPay)
          .expiresAt(expiresAt)
          .createdAt(now)
          .updatedAt(now)
          .build();

    repository.persistAndFlush(appointment);
    appointment.assignCode("APT-%04d".formatted(appointment.getId()));
    repository.getEntityManager().flush();

    AppointmentServiceItem appointmentService = AppointmentServiceItem.create(
          new AppointmentServiceId(appointment.getId(), service.getId()),
          service,
          service.getPrice(),
          service.getDurationMin());
    appointmentServiceRepository.persistAndFlush(appointmentService);

    return mapper.toResponse(appointment, appointmentService, null);
  }

  @Transactional
  public List<AppointmentResponse> findByBarbershopIdAndDateRange(
        Long barbershopId, LocalDate from, LocalDate to) {
    if (from.isAfter(to)) {
      throw new BadRequestException("La fecha inicial no puede ser posterior a la fecha final");
    }

    OffsetDateTime fromInclusive = from.atStartOfDay(BARBERSHOP_TIME_ZONE).toOffsetDateTime();
    OffsetDateTime toExclusive = to.plusDays(1).atStartOfDay(BARBERSHOP_TIME_ZONE).toOffsetDateTime();

    List<Appointment> appointments =
          repository.findByBarbershopIdAndStartAtBetween(barbershopId, fromInclusive, toExclusive);
    if (appointments.isEmpty()) {
      return List.of();
    }

    Set<Long> appointmentIds = appointments.stream()
          .map(Appointment::getId)
          .collect(Collectors.toSet());
    Map<Long, AppointmentServiceItem> servicesByAppointment = new HashMap<>();
    appointmentServiceRepository.findByAppointmentIds(appointmentIds)
          .forEach(item -> servicesByAppointment.putIfAbsent(item.getId().getAppointmentId(), item));
    Map<Long, String> paymentOperationsByAppointment = new HashMap<>();
    paymentRepository.findByAppointmentIds(appointmentIds)
          .forEach(payment -> paymentOperationsByAppointment.putIfAbsent(
                payment.getAppointmentId(), payment.getOperationNumber()));

    return appointments.stream()
          .map(appointment -> mapper.toResponse(
                appointment,
                servicesByAppointment.get(appointment.getId()),
                paymentOperationsByAppointment.get(appointment.getId())))
          .toList();
  }
}
