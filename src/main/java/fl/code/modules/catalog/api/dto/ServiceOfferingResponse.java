package fl.code.modules.catalog.api.dto;

import java.math.BigDecimal;

/**
 * Servicio tal como lo ve el cliente al elegir qué reservar.
 *
 * <p>Los nombres de los campos son los mismos de la versión anterior
 * para no romper al front (por ejemplo {@code durationMin}).
 *
 * @param id           identificador del servicio
 * @param barbershopId barbería a la que pertenece
 * @param name         nombre, por ejemplo "Corte clásico"
 * @param description  descripción opcional
 * @param price        precio en soles
 * @param durationMin  duración en minutos
 * @param imageUrl     imagen opcional
 */
public record ServiceOfferingResponse(
      Long id,
      Long barbershopId,
      String name,
      String description,
      BigDecimal price,
      Integer durationMin,
      String imageUrl
) {
}