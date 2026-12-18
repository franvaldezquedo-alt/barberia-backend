package fl.code.modules.payment.repository;

import fl.code.modules.payment.model.Payment;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Set;

@ApplicationScoped
public class PaymentRepository implements PanacheRepositoryBase<Payment, Long> {

  private final EntityManager entityManager;

  public PaymentRepository(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  public List<Payment> findByAppointmentIds(Set<Long> appointmentIds) {
    return entityManager.createQuery(
                "select payment from Payment payment "
                      + "where payment.appointmentId in :appointmentIds "
                      + "order by payment.createdAt desc, payment.id desc",
                Payment.class)
          .setParameter("appointmentIds", appointmentIds)
          .getResultList();
  }
}
