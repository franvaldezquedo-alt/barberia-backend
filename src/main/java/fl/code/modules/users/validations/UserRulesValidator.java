package fl.code.modules.users.validations;

import fl.code.modules.users.model.NewUser;
import fl.code.shared.exceptions.BusinessException;
import fl.code.shared.error.ErrorCode;
import jakarta.enterprise.context.ApplicationScoped;

/** Reglas que dependen del rol. El formato de los campos se valida en los DTOs. */
@ApplicationScoped
public class UserRulesValidator {

  public void validate(NewUser user) {
    boolean requires = user.role().requiresBarbershop();
    boolean has = user.barbershopId() != null;

    if (requires && !has) {
      throw new BusinessException(ErrorCode.BARBERSHOP_REQUIRED);
    }
    if (!requires && has) {
      throw new BusinessException(ErrorCode.BARBERSHOP_NOT_ALLOWED);
    }
  }
}
