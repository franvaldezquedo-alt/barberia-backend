package fl.code.modules.catalog.application;

import fl.code.modules.catalog.domain.ServiceOffering;

/**
 * Punto de entrada del catálogo para otros módulos.
 *
 * <p>Devuelve la entidad, no un DTO, porque quien la usa (por ejemplo {@code appointment})
 * necesita guardar una relación JPA con ella.
 */
public interface ServiceOfferingProvider {

  /**
   * Obtiene un servicio que se pueda reservar en la barbería indicada.
   *
   * @param serviceId    servicio elegido por el cliente
   * @param barbershopId barbería donde se reserva
   * @return el servicio activo
   * @throws fl.code.shared.error.BusinessException {@code SERVICE_NOT_FOUND} si no existe,
   *         está inactivo o pertenece a otra barbería
   */
  ServiceOffering getBookableService(Long serviceId, Long barbershopId);
}