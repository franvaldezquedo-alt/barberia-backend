package fl.code.modules.appointment.infrastructure;

import fl.code.modules.appointment.domain.AppointmentStatus;
import fl.code.modules.appointment.domain.AppointmentStatusCode;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

/** Acceso a la tabla {@code appointment_status}. Interno del módulo. */
@ApplicationScoped
public class AppointmentStatusRepository implements PanacheRepositoryBase<AppointmentStatus, Short> {

  public Optional<AppointmentStatus> findByCode(AppointmentStatusCode statusCode) {
    return find("code", statusCode.code()).firstResultOptional();
  }
}