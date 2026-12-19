package fl.code.modules.appointment.infrastructure;

import fl.code.modules.appointment.domain.AppointmentServiceId;
import fl.code.modules.appointment.domain.AppointmentServiceItem;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Collection;
import java.util.List;

/** Acceso a la tabla {@code appointment_service}. Interno del módulo. */
@ApplicationScoped
public class AppointmentServiceItemRepository
      implements PanacheRepositoryBase<AppointmentServiceItem, AppointmentServiceId> {

  /**
   * Servicios de varias citas en una sola consulta, con el servicio ya cargado.
   *
   * @param appointmentIds citas a consultar; no debe estar vacía
   */
  public List<AppointmentServiceItem> findByAppointmentIds(Collection<Long> appointmentIds) {
    return getEntityManager().createQuery("""
                select item from AppointmentServiceItem item
                join fetch item.service
                where item.id.appointmentId in :appointmentIds
                order by item.id.appointmentId, item.id.serviceId
                """, AppointmentServiceItem.class)
          .setParameter("appointmentIds", appointmentIds)
          .getResultList();
  }
}