package fl.code.modules.users.application.impl;

import fl.code.modules.roles.domain.RoleCode;
import fl.code.modules.users.application.BarberProvider;
import fl.code.modules.users.application.ClientProvider;
import fl.code.modules.users.application.UserLookup;
import fl.code.modules.users.domain.EmailNormalizer;
import fl.code.modules.users.domain.User;
import fl.code.modules.users.domain.UserErrorCode;
import fl.code.modules.users.infrastructure.UserRepository;
import fl.code.shared.error.BusinessException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.Optional;

/**
 * Implementa las búsquedas que necesitan otros módulos.
 *
 * <p>Una sola clase para dos interfaces: {@code auth} solo ve {@link UserLookup}
 * y {@code appointment} solo ve {@link BarberProvider} (segregación de interfaces).
 */
@ApplicationScoped
public class DefaultUserLookup implements UserLookup, BarberProvider, ClientProvider {

  private final UserRepository userRepository;

  public DefaultUserLookup(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public Optional<User> findByMail(String mail) {
    return userRepository.findByMail(EmailNormalizer.normalize(mail));
  }

  @Override
  public Optional<User> findActiveById(Long userId) {
    return userRepository.findActiveById(userId);
  }

  @Override
  public User getById(Long userId) {
    return userRepository.findByIdOptional(userId)
          .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
  }

  /** {@code MANDATORY}: sin una transacción activa, el bloqueo se liberaría en el acto y no serviría. */
  @Override
  @Transactional(Transactional.TxType.MANDATORY)
  public User lockBookableBarber(Long barberId, Long barbershopId) {
    return userRepository.findActiveByIdAndBarbershopIdAndRoleForUpdate(barberId, barbershopId, RoleCode.BARBER)
          .orElseThrow(() -> new BusinessException(UserErrorCode.BARBER_NOT_FOUND));
  }

  @Override
  public User getActiveClient(Long clientId) {
    return userRepository.findActiveByIdAndRole(clientId, RoleCode.CLIENT)
          .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
  }
}