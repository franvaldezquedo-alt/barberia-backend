package fl.code.modules.appointment.repository;

import fl.code.modules.appointment.model.Appointment;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class AppointmentRepository implements PanacheRepositoryBase<Appointment, Long> {

  private final EntityManager entityManager;

  public AppointmentRepository(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  public List<Appointment> findByBarbershopIdAndStartAtBetween(
        Long barbershopId, OffsetDateTime fromInclusive, OffsetDateTime toExclusive) {
    return entityManager.createQuery(
                "select appointment from Appointment appointment "
                      + "join fetch appointment.barber "
                      + "left join fetch appointment.client "
                      + "join fetch appointment.status "
                      + "where appointment.barbershopId = :barbershopId "
                      + "and appointment.startAt >= :fromInclusive "
                      + "and appointment.startAt < :toExclusive "
                      + "order by appointment.startAt",
                Appointment.class)
          .setParameter("barbershopId", barbershopId)
          .setParameter("fromInclusive", fromInclusive)
          .setParameter("toExclusive", toExclusive)
          .getResultList();
  }

  public boolean existsOverlappingAppointment(Long barberId, OffsetDateTime startAt,
                                              OffsetDateTime endAt, OffsetDateTime now) {
    return entityManager.createQuery(
                "select count(appointment) from Appointment appointment "
                      + "where appointment.barberId = :barberId "
                      + "and appointment.startAt < :endAt "
                      + "and appointment.endAt > :startAt "
                      + "and appointment.status.finalStatus = false "
                      + "and (appointment.status.code <> :pendingCode "
                      + "or appointment.expiresAt is null "
                      + "or appointment.expiresAt > :now)",
                Long.class)
          .setParameter("barberId", barberId)
          .setParameter("startAt", startAt)
          .setParameter("endAt", endAt)
          .setParameter("pendingCode", "PENDING_PAYMENT")
          .setParameter("now", now)
          .getSingleResult() > 0;
  }
}
