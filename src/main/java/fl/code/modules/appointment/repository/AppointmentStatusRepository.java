package fl.code.modules.appointment.repository;

import fl.code.modules.appointment.model.AppointmentStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class AppointmentStatusRepository implements PanacheRepositoryBase<AppointmentStatus, Short> {

  public Optional<AppointmentStatus> findByCode(String code) {
    return find("code", code).firstResultOptional();
  }
}
