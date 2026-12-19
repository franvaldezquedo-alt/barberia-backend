package fl.code.modules.appointment.infrastructure;

import fl.code.modules.appointment.domain.Appointment;
import fl.code.modules.appointment.domain.AppointmentStatusCode;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.TypedQuery;

import java.time.OffsetDateTime;
import java.util.List;

/** Acceso a la tabla {@code appointment}. Interno del módulo. */
@ApplicationScoped
public class AppointmentRepository implements PanacheRepositoryBase<Appointment, Long> {

  private static final String AGENDA_QUERY = """
        select appointment from Appointment appointment
        join fetch appointment.barber
        left join fetch appointment.client
        join fetch appointment.status
        where appointment.barbershopId = :barbershopId
          and appointment.startAt >= :fromInclusive
          and appointment.startAt < :toExclusive
        """;

  private static final String BARBER_FILTER = " and appointment.barber.id = :barberId";
  private static final String AGENDA_ORDER = " order by appointment.startAt";

  /**
   * Citas de una barbería que empiezan en el rango {@code [fromInclusive, toExclusive)}.
   *
   * <p>Trae barbero, cliente y estado en la misma consulta ({@code join fetch}) para evitar N+1.
   * El filtro por barbero se agrega solo si se pide. No se usa {@code :barberId is null},
   * porque PostgreSQL no puede deducir el tipo de un parámetro nulo.
   *
   * @param barberId barbero a filtrar, o {@code null} para toda la barbería
   */
  public List<Appointment> findAgenda(Long barbershopId, Long barberId,
                                      OffsetDateTime fromInclusive, OffsetDateTime toExclusive) {
    String jpql = AGENDA_QUERY + (barberId != null ? BARBER_FILTER : "") + AGENDA_ORDER;

    TypedQuery<Appointment> query = getEntityManager().createQuery(jpql, Appointment.class)
          .setParameter("barbershopId", barbershopId)
          .setParameter("fromInclusive", fromInclusive)
          .setParameter("toExclusive", toExclusive);
    if (barberId != null) {
      query.setParameter("barberId", barberId);
    }
    return query.getResultList();
  }

  /** Citas de un cliente registrado, ordenadas cronológicamente. */
  public List<Appointment> findByClientId(Long clientId) {
    return getEntityManager().createQuery("""
                select appointment from Appointment appointment
                join fetch appointment.barber
                left join fetch appointment.client
                join fetch appointment.status
                where appointment.client.id = :clientId
                order by appointment.startAt
                """, Appointment.class)
          .setParameter("clientId", clientId)
          .getResultList();
  }

  /**
   * Indica si el barbero ya tiene una cita que se cruce con {@code [startAt, endAt)}.
   *
   * <p>Ocupan el horario las citas en estado no final. Si están pendientes de pago,
   * solo mientras no hayan vencido.
   */
  public boolean existsOverlapping(Long barberId, OffsetDateTime startAt,
                                   OffsetDateTime endAt, OffsetDateTime now) {
    return count("""
                barber.id = :barberId
                and startAt < :endAt
                and endAt > :startAt
                and status.finalStatus = false
                and (status.code <> :pendingCode or expiresAt is null or expiresAt > :now)
                """,
          Parameters.with("barberId", barberId)
                .and("startAt", startAt)
                .and("endAt", endAt)
                .and("pendingCode", AppointmentStatusCode.PENDING_PAYMENT.code())
                .and("now", now)) > 0;
  }

  /**
   * Citas pendientes de pago y vigentes asociadas a un celular, ya sea porque el invitado lo
   * escribió o porque es el celular de la cuenta del cliente. Así no se puede evadir el límite
   * alternando entre reservar con cuenta y como invitado.
   *
   * <p>{@code left join} explícito: un {@code client.phone} implícito sería un inner join
   * y dejaría fuera las reservas de invitados.
   */
  public long countActivePendingByPhone(String phone, OffsetDateTime now) {
    return getEntityManager().createQuery("""
                select count(appointment) from Appointment appointment
                left join appointment.client client
                where (appointment.guestPhone = :phone or client.phone = :phone)
                  and appointment.status.code = :pendingCode
                  and appointment.expiresAt > :now
                """, Long.class)
          .setParameter("phone", phone)
          .setParameter("pendingCode", AppointmentStatusCode.PENDING_PAYMENT.code())
          .setParameter("now", now)
          .getSingleResult();
  }
}