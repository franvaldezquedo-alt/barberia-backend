package fl.code.shared.persistence;

import org.hibernate.exception.ConstraintViolationException;

import java.util.Optional;

/**
 * Utilidades para traducir errores de PostgreSQL a errores de negocio.
 *
 * <p>Los repositorios las usan para cubrir carreras que una validación previa no detecta,
 * por ejemplo dos registros simultáneos con el mismo correo:
 *
 * <pre>{@code
 * try {
 *   persistAndFlush(user);
 * } catch (PersistenceException e) {
 *   PersistenceErrors.findConstraintViolation(e)
 *       .filter(v -> PersistenceErrors.UNIQUE_VIOLATION.equals(v.getSQLState()))
 *       .ifPresent(v -> { throw new BusinessException(UserErrorCode.USER_ALREADY_EXISTS, e); });
 *   throw e;
 * }
 * }</pre>
 */
public final class PersistenceErrors {

  /** SQLSTATE de PostgreSQL para una restricción UNIQUE violada. */
  public static final String UNIQUE_VIOLATION = "23505";

  /** SQLSTATE de PostgreSQL para una clave foránea violada. */
  public static final String FOREIGN_KEY_VIOLATION = "23503";

  /** SQLSTATE de PostgreSQL para una restricción EXCLUDE violada (rangos que se solapan). */
  public static final String EXCLUSION_VIOLATION = "23P01";

  private PersistenceErrors() {
  }

  /**
   * Recorre la cadena de causas y devuelve la primera violación de restricción que encuentre.
   *
   * @param throwable excepción lanzada por JPA o Hibernate
   * @return la violación, o vacío si el error no fue por una restricción
   */
  public static Optional<ConstraintViolationException> findConstraintViolation(Throwable throwable) {
    for (Throwable current = throwable; current != null; current = current.getCause()) {
      if (current instanceof ConstraintViolationException violation) {
        return Optional.of(violation);
      }
    }
    return Optional.empty();
  }
}