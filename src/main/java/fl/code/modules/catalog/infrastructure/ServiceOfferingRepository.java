package fl.code.modules.catalog.infrastructure;

import fl.code.modules.catalog.domain.ServiceOffering;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla {@code service}.
 *
 * <p>Es interno del módulo: otros módulos deben usar
 * {@link fl.code.modules.catalog.application.ServiceOfferingProvider}.
 */
@ApplicationScoped
public class ServiceOfferingRepository implements PanacheRepositoryBase<ServiceOffering, Long> {

  /**
   * Servicios activos de una barbería, ordenados por nombre.
   *
   * @param barbershopId barbería
   * @return lista vacía si no tiene servicios activos
   */
  public List<ServiceOffering> findActiveByBarbershopId(Long barbershopId) {
    return list("barbershopId = ?1 and active = true", Sort.by("name"), barbershopId);
  }

  /**
   * Un servicio activo que pertenezca a la barbería indicada.
   * Filtrar por barbería evita reservar en la barbería A un servicio de la barbería B.
   *
   * @param serviceId    servicio
   * @param barbershopId barbería
   * @return vacío si no existe, está inactivo o es de otra barbería
   */
  public Optional<ServiceOffering> findActiveByIdAndBarbershopId(Long serviceId, Long barbershopId) {
    return find("id = ?1 and barbershopId = ?2 and active = true", serviceId, barbershopId)
          .firstResultOptional();
  }
}