package fl.code.modules.users.infrastructure;

import fl.code.modules.roles.domain.RoleCode;
import fl.code.modules.users.domain.User;
import fl.code.modules.users.domain.UserErrorCode;
import fl.code.shared.error.BusinessException;
import fl.code.shared.persistence.PersistenceErrors;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import org.hibernate.exception.ConstraintViolationException;

import java.util.List;
import java.util.Optional;

/**
 * Acceso a la tabla {@code users}.
 *
 * <p>Es interno del módulo: otros módulos usan las interfaces de
 * {@code fl.code.modules.users.application}.
 */
@ApplicationScoped
public class UserRepository implements PanacheRepositoryBase<User, Long> {

  /** Nombre de la FK {@code users.id_barbershop → barbershop}, tal como está en la base de datos. */
  private static final String FK_USERS_BARBERSHOP = "fk_users_barbershop";

  /**
   * @param normalizedMail correo ya normalizado con
   *                       {@link fl.code.modules.users.domain.EmailNormalizer}
   */
  public Optional<User> findByMail(String normalizedMail) {
    return find("mail", normalizedMail).firstResultOptional();
  }

  public Optional<User> findActiveById(Long userId) {
    return find("id = ?1 and active = true", userId).firstResultOptional();
  }

  /** Usuarios activos de una barbería con un rol dado, ordenados por nombre. */
  public List<User> findActiveByBarbershopIdAndRole(Long barbershopId, RoleCode roleCode) {
    return list("barbershopId = ?1 and role.code = ?2 and active = true",
          Sort.by("name"), barbershopId, roleCode.code());
  }

  /**
   * Igual que una búsqueda normal, pero bloquea la fila del usuario ({@code SELECT ... FOR UPDATE})
   * hasta que termine la transacción. Dos reservas simultáneas para el mismo barbero quedan
   * en fila, y la segunda ya ve la cita de la primera al validar el cruce de horarios.
   */
  public Optional<User> findActiveByIdAndBarbershopIdAndRoleForUpdate(
        Long userId, Long barbershopId, RoleCode roleCode) {
    return find("id = ?1 and barbershopId = ?2 and role.code = ?3 and active = true",
          userId, barbershopId, roleCode.code())
          .withLock(LockModeType.PESSIMISTIC_WRITE)
          .firstResultOptional();
  }

  public boolean existsByPhoneOrMail(String phone, String normalizedMail) {
    return count("phone = ?1 or mail = ?2", phone, normalizedMail) > 0;
  }

  /** Usuario activo con un rol dado. */
  public Optional<User> findActiveByIdAndRole(Long userId, RoleCode roleCode) {
    return find("id = ?1 and role.code = ?2 and active = true", userId, roleCode.code())
          .firstResultOptional();
  }

  /**
   * Inserta el usuario y traduce las restricciones de la base de datos a errores de negocio.
   *
   * <p>Cubre el caso que {@link #existsByPhoneOrMail} no puede detectar: dos registros
   * simultáneos con el mismo correo. Ambos pasan la verificación, pero el índice único
   * deja insertar solo a uno.
   *
   * @throws BusinessException {@code USER_ALREADY_EXISTS} o {@code BARBERSHOP_NOT_FOUND}
   */
  public void insert(User user) {
    try {
      persistAndFlush(user);
    } catch (PersistenceException exception) {
      throw translate(exception);
    }
  }

  private static RuntimeException translate(PersistenceException exception) {
    Optional<ConstraintViolationException> violation = PersistenceErrors.findConstraintViolation(exception);
    if (violation.isEmpty()) {
      return exception;
    }

    ConstraintViolationException constraint = violation.get();
    if (PersistenceErrors.UNIQUE_VIOLATION.equals(constraint.getSQLState())) {
      return new BusinessException(UserErrorCode.USER_ALREADY_EXISTS, exception);
    }
    if (FK_USERS_BARBERSHOP.equalsIgnoreCase(constraint.getConstraintName())) {
      return new BusinessException(UserErrorCode.BARBERSHOP_NOT_FOUND, exception);
    }
    return exception;
  }
}