package fl.code.modules.appointment.application.impl;

import fl.code.modules.appointment.api.dto.response.AppointmentResponse;
import fl.code.modules.appointment.application.AppointmentQueryService;
import fl.code.modules.appointment.application.AppointmentScope;
import fl.code.modules.appointment.application.AppointmentSettings;
import fl.code.modules.appointment.application.mapper.AppointmentMapper;
import fl.code.modules.appointment.domain.Appointment;
import fl.code.modules.appointment.domain.AppointmentErrorCode;
import fl.code.modules.appointment.domain.AppointmentServiceItem;
import fl.code.modules.appointment.infrastructure.AppointmentRepository;
import fl.code.modules.appointment.infrastructure.AppointmentServiceItemRepository;
import fl.code.modules.payment.application.PaymentQueryService;
import fl.code.shared.error.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implementación de {@link AppointmentQueryService}.
 *
 * <p>Arma la agenda con 3 consultas, sin importar cuántas citas haya:
 * citas (con barbero, cliente y estado), servicios y pagos.
 */
@ApplicationScoped
public class DefaultAppointmentQueryService implements AppointmentQueryService {

  private final AppointmentRepository appointmentRepository;
  private final AppointmentServiceItemRepository appointmentServiceItemRepository;
  private final PaymentQueryService paymentQueryService;
  private final AppointmentMapper appointmentMapper;
  private final AppointmentSettings appointmentSettings;
  private final Clock clock;

  public DefaultAppointmentQueryService(AppointmentRepository appointmentRepository,
                                        AppointmentServiceItemRepository appointmentServiceItemRepository,
                                        PaymentQueryService paymentQueryService,
                                        AppointmentMapper appointmentMapper,
                                        AppointmentSettings appointmentSettings,
                                        Clock clock) {
    this.appointmentRepository = appointmentRepository;
    this.appointmentServiceItemRepository = appointmentServiceItemRepository;
    this.paymentQueryService = paymentQueryService;
    this.appointmentMapper = appointmentMapper;
    this.appointmentSettings = appointmentSettings;
    this.clock = clock;
  }

  @Override
  public List<AppointmentResponse> findAgenda(AppointmentScope scope, LocalDate from, LocalDate to) {
    requireValidRange(from, to);

    // "Del 18 al 18" en Lima es [18 00:00-05:00, 19 00:00-05:00).
    ZoneId businessZone = clock.getZone();
    OffsetDateTime fromInclusive = from.atStartOfDay(businessZone).toOffsetDateTime();
    OffsetDateTime toExclusive = to.plusDays(1).atStartOfDay(businessZone).toOffsetDateTime();

    List<Appointment> appointments = appointmentRepository.findAgenda(
          scope.barbershopId(), scope.barberId(), fromInclusive, toExclusive);
    return toResponses(appointments);
  }

  @Override
  public List<AppointmentResponse> findByClientId(Long clientId) {
    return toResponses(appointmentRepository.findByClientId(clientId));
  }

  private List<AppointmentResponse> toResponses(List<Appointment> appointments) {
    if (appointments.isEmpty()) {
      return List.of();
    }

    Set<Long> appointmentIds = appointments.stream()
          .map(Appointment::getId)
          .collect(Collectors.toUnmodifiableSet());
    Map<Long, AppointmentServiceItem> serviceByAppointment = firstServiceByAppointment(appointmentIds);
    Map<Long, String> operationByAppointment = paymentQueryService.findLatestOperationNumbers(appointmentIds);

    return appointments.stream()
          .map(appointment -> appointmentMapper.toResponse(
                appointment,
                serviceByAppointment.get(appointment.getId()),
                operationByAppointment.get(appointment.getId())))
          .toList();
  }

  private void requireValidRange(LocalDate from, LocalDate to) {
    if (from.isAfter(to)) {
      throw new BusinessException(AppointmentErrorCode.INVALID_DATE_RANGE);
    }
    long days = ChronoUnit.DAYS.between(from, to) + 1;
    if (days > appointmentSettings.maxQueryRangeDays()) {
      throw new BusinessException(AppointmentErrorCode.DATE_RANGE_TOO_LARGE);
    }
  }

  /**
   * Por ahora cada cita tiene un solo servicio. Si en el futuro tiene varios,
   * este es el único punto que hay que cambiar (y el DTO).
   */
  private Map<Long, AppointmentServiceItem> firstServiceByAppointment(Set<Long> appointmentIds) {
    return appointmentServiceItemRepository.findByAppointmentIds(appointmentIds).stream()
          .collect(Collectors.toUnmodifiableMap(
                item -> item.getId().getAppointmentId(),
                item -> item,
                (first, ignored) -> first));
  }
}