package fl.code.modules.catalog.application;

import fl.code.modules.catalog.api.dto.ServiceOfferingResponse;

import java.util.List;

/** Consultas del catálogo que se exponen por HTTP. */
public interface CatalogQueryService {

  /**
   * Servicios que un cliente puede reservar en una barbería.
   *
   * @param barbershopId barbería
   * @return servicios activos ordenados por nombre; lista vacía si no hay
   */
  List<ServiceOfferingResponse> findActiveByBarbershopId(Long barbershopId);
}