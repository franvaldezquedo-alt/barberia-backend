package fl.code.modules.users.repository;

import fl.code.modules.users.model.User;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
public class UserRepository implements PanacheRepositoryBase<User, Long> {

  public Optional<User> findByUserEmail(String email) {
    return find("mail", email).firstResultOptional();
  }

  public boolean existsByUsernameOrMail(String username, String mail) {
    return count("user = ?1 or mail = ?2", username, mail) > 0;
  }
}