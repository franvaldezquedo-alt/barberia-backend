package fl.code.modules.users.repository;

import fl.code.modules.users.model.User;
import fl.code.shared.exceptions.BusinessException;
import fl.code.shared.error.ErrorCode;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.PersistenceException;
import org.hibernate.exception.ConstraintViolationException;

import java.util.Optional;

@ApplicationScoped
public class UserRepository implements PanacheRepositoryBase<User, Long> {

  private static final String UNIQUE_VIOLATION = "23505";
  private static final String FK_BARBERSHOP = "fk_users_barbershop";

  public Optional<User> findByMail(String mail) {
    return find("mail", mail).firstResultOptional();
  }

  public boolean existsByPhoneOrMail(String phone, String mail) {
    return count("phone = ?1 or mail = ?2", phone, mail) > 0;
  }

  /**
   * Inserta y traduce las restricciones de la base a errores de negocio.
   * Cubre dos registros simultáneos, que existsByPhoneOrMail no puede detectar.
   */
  public void insert(User user) {
    try {
      persistAndFlush(user);
    } catch (PersistenceException e) {
      throw translate(e);
    }
  }

  static RuntimeException translate(PersistenceException e) {
    for (Throwable t = e; t != null; t = t.getCause()) {
      if (t instanceof ConstraintViolationException c) {
        if (UNIQUE_VIOLATION.equals(c.getSQLState())) {
          return new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }
        if (FK_BARBERSHOP.equals(c.getConstraintName())) {
          return new BusinessException(ErrorCode.BARBERSHOP_NOT_FOUND);
        }
      }
    }
    return e;
  }
}
