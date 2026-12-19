package fl.code.modules.users.application;

import fl.code.modules.users.api.dto.response.BarberSummaryResponse;
import fl.code.modules.users.api.dto.response.UserResponse;
import fl.code.modules.users.application.command.NewStaffMember;

import java.util.List;

/**
 * Personal de las barberías: administradores y barberos.
 *
 * <p>La usa la API y también el módulo {@code barbershop}, que crea al admin
 * dentro de la misma transacción en la que crea la barbería.
 */
public interface StaffService {

  /**
   * Crea el administrador de una barbería. Si ya hay una transacción abierta, se une a ella.
   *
   * @param member       datos del administrador
   * @param barbershopId barbería que administrará
   */
  UserResponse createBarbershopAdmin(NewStaffMember member, Long barbershopId);

  /**
   * Crea un barbero en la barbería indicada.
   *
   * @param member       datos del barbero
   * @param barbershopId barbería del admin que lo crea (sale del token, nunca del body)
   */
  UserResponse createBarber(NewStaffMember member, Long barbershopId);

  /** Barberos activos de una barbería, ordenados por nombre, para que el cliente elija. */
  List<BarberSummaryResponse> findActiveBarbers(Long barbershopId);
}