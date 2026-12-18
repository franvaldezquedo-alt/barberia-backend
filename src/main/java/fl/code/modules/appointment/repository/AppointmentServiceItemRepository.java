package fl.code.modules.appointment.repository;

import fl.code.modules.appointment.model.AppointmentServiceItem;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Set;

@ApplicationScoped
public class AppointmentServiceItemRepository
      implements PanacheRepositoryBase<AppointmentServiceItem, fl.code.modules.appointment.model.AppointmentServiceId> {

  private final EntityManager entityManager;

  public AppointmentServiceItemRepository(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  public List<AppointmentServiceItem> findByAppointmentIds(Set<Long> appointmentIds) {
    return entityManager.createQuery(
                "select item from AppointmentServiceItem item "
                      + "join fetch item.service "
                      + "where item.id.appointmentId in :appointmentIds "
                      + "order by item.id.appointmentId, item.id.serviceId",
                AppointmentServiceItem.class)
          .setParameter("appointmentIds", appointmentIds)
          .getResultList();
  }
}
