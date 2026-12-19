package fl.code.modules.appointment.application.impl;

import fl.code.modules.appointment.api.dto.request.CreateAppointmentRequest;
import fl.code.modules.appointment.api.dto.request.CreateClientAppointmentRequest;
import fl.code.modules.appointment.api.dto.response.AppointmentResponse;
import fl.code.modules.appointment.application.AppointmentBookingService;
import fl.code.modules.appointment.application.AppointmentSettings;
import fl.code.modules.appointment.application.code.AppointmentCodeGenerator;
import fl.code.modules.appointment.application.mapper.AppointmentMapper;
import fl.code.modules.appointment.domain.Appointment;
import fl.code.modules.appointment.domain.AppointmentErrorCode;
import fl.code.modules.appointment.domain.AppointmentServiceItem;
import fl.code.modules.appointment.domain.AppointmentStatus;
import fl.code.modules.appointment.domain.AppointmentStatusCode;
import fl.code.modules.appointment.domain.Booker;
import fl.code.modules.appointment.domain.Guest;
import fl.code.modules.appointment.domain.RegisteredClient;
import fl.code.modules.appointment.infrastructure.AppointmentRepository;
import fl.code.modules.appointment.infrastructure.AppointmentServiceItemRepository;
import fl.code.modules.appointment.infrastructure.AppointmentStatusRepository;
import fl.code.modules.barbershop.application.BarbershopProvider;
import fl.code.modules.barbershop.domain.Barbershop;
import fl.code.modules.catalog.application.ServiceOfferingProvider;
import fl.code.modules.catalog.domain.ServiceOffering;
import fl.code.modules.users.application.BarberProvider;
import fl.code.modules.users.application.ClientProvider;
import fl.code.modules.users.domain.User;
import fl.code.shared.error.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;

/**
 * Implementación de {@link AppointmentBookingService}.
 *
 * <p>Invitado y cliente registrado comparten todo el flujo en {@link #book}. Lo único que cambia
 * es el {@link Booker}: de dónde salen los datos de contacto y qué columnas se llenan.
 *
 * <p>El orden de los pasos es deliberado:
 * <ol>
 *   <li>Validaciones baratas, sin bloqueos: fecha futura y límite de reservas pendientes.</li>
 *   <li>Lecturas de otros módulos: barbería, servicio y estado.</li>
 *   <li>Bloqueo del barbero lo más tarde posible, para retenerlo el menor tiempo.</li>
 *   <li>Validación de cruce y guardado, ya con el barbero bloqueado.</li>
 * </ol>
 */
@ApplicationScoped
public class DefaultAppointmentBookingService implements AppointmentBookingService {

  private final AppointmentRepository appointmentRepository;
  private final AppointmentServiceItemRepository appointmentServiceItemRepository;
  private final AppointmentStatusRepository appointmentStatusRepository;
  private final BarbershopProvider barbershopProvider;
  private final ServiceOfferingProvider serviceOfferingProvider;
  private final BarberProvider barberProvider;
  private final ClientProvider clientProvider;
  private final AppointmentCodeGenerator appointmentCodeGenerator;
  private final AppointmentMapper appointmentMapper;
  private final AppointmentSettings appointmentSettings;
  private final Clock clock;

  public DefaultAppointmentBookingService(AppointmentRepository appointmentRepository,
                                          AppointmentServiceItemRepository appointmentServiceItemRepository,
                                          AppointmentStatusRepository appointmentStatusRepository,
                                          BarbershopProvider barbershopProvider,
                                          ServiceOfferingProvider serviceOfferingProvider,
                                          BarberProvider barberProvider,
                                          ClientProvider clientProvider,
                                          AppointmentCodeGenerator appointmentCodeGenerator,
                                          AppointmentMapper appointmentMapper,
                                          AppointmentSettings appointmentSettings,
                                          Clock clock) {
    this.appointmentRepository = appointmentRepository;
    this.appointmentServiceItemRepository = appointmentServiceItemRepository;
    this.appointmentStatusRepository = appointmentStatusRepository;
    this.barbershopProvider = barbershopProvider;
    this.serviceOfferingProvider = serviceOfferingProvider;
    this.barberProvider = barberProvider;
    this.clientProvider = clientProvider;
    this.appointmentCodeGenerator = appointmentCodeGenerator;
    this.appointmentMapper = appointmentMapper;
    this.appointmentSettings = appointmentSettings;
    this.clock = clock;
  }

  @Override
  @Transactional
  public AppointmentResponse bookForGuest(Long barbershopId, CreateAppointmentRequest request) {
    Guest guest = new Guest(request.guestName(), request.guestPhone());
    return book(barbershopId, request.barberId(), request.serviceId(), request.startAt(), guest);
  }

  @Override
  @Transactional
  public AppointmentResponse bookForClient(Long barbershopId, Long clientId,
                                           CreateClientAppointmentRequest request) {
    RegisteredClient client = new RegisteredClient(clientProvider.getActiveClient(clientId));
    return book(barbershopId, request.barberId(), request.serviceId(), request.startAt(), client);
  }

  /** Flujo común. Se ejecuta dentro de la transacción del método público que lo llama. */
  private AppointmentResponse book(Long barbershopId, Long barberId, Long serviceId,
                                   OffsetDateTime startAt, Booker booker) {
    OffsetDateTime now = OffsetDateTime.now(clock);

    requireFutureStart(startAt, now);
    requirePendingLimitNotReached(booker.contactPhone(), now);

    Barbershop barbershop = barbershopProvider.getBookableBarbershop(barbershopId);
    ServiceOffering service = serviceOfferingProvider.getBookableService(serviceId, barbershopId);
    AppointmentStatus pendingStatus = getPendingStatus();
    User barber = barberProvider.lockBookableBarber(barberId, barbershopId);

    Appointment appointment = Appointment.reserve(
          appointmentCodeGenerator.nextCode(),
          barbershop,
          barber,
          service,
          pendingStatus,
          booker,
          startAt,
          now,
          Duration.ofMinutes(appointmentSettings.paymentWindowMinutes()));

    requireSlotAvailable(appointment, now);

    appointmentRepository.persist(appointment);
    AppointmentServiceItem serviceItem = AppointmentServiceItem.snapshotOf(appointment, service);
    appointmentServiceItemRepository.persist(serviceItem);

    return appointmentMapper.toResponse(appointment, serviceItem, null);
  }

  private static void requireFutureStart(OffsetDateTime startAt, OffsetDateTime now) {
    if (!startAt.isAfter(now)) {
      throw new BusinessException(AppointmentErrorCode.APPOINTMENT_START_IN_PAST);
    }
  }

  /**
   * Límite blando: dos peticiones simultáneas con el mismo celular podrían pasar ambas.
   * Es aceptable, porque el objetivo es frenar el abuso, no contar con exactitud.
   */
  private void requirePendingLimitNotReached(String phone, OffsetDateTime now) {
    long pending = appointmentRepository.countActivePendingByPhone(phone, now);
    if (pending >= appointmentSettings.maxPendingPerPhone()) {
      throw new BusinessException(AppointmentErrorCode.TOO_MANY_PENDING_APPOINTMENTS);
    }
  }

  private AppointmentStatus getPendingStatus() {
    return appointmentStatusRepository.findByCode(AppointmentStatusCode.PENDING_PAYMENT)
          .orElseThrow(() -> new BusinessException(AppointmentErrorCode.APPOINTMENT_STATUS_NOT_CONFIGURED));
  }

  /** Se ejecuta con el barbero bloqueado: ninguna otra reserva suya puede colarse entre la validación y el INSERT. */
  private void requireSlotAvailable(Appointment appointment, OffsetDateTime now) {
    boolean overlaps = appointmentRepository.existsOverlapping(
          appointment.getBarber().getId(), appointment.getStartAt(), appointment.getEndAt(), now);
    if (overlaps) {
      throw new BusinessException(AppointmentErrorCode.APPOINTMENT_SLOT_UNAVAILABLE);
    }
  }
}