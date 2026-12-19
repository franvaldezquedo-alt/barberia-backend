package fl.code.modules.appointment.domain;

import java.util.Objects;

/**
 * Cliente que reserva sin cuenta: solo nombre y celular, para que la barbería lo contacte.
 *
 * @param name  nombre sin espacios en los extremos
 * @param phone celular peruano
 */
public record Guest(String name, String phone) implements Booker {

  public Guest {
    name = Objects.requireNonNull(name, "name").trim();
    phone = Objects.requireNonNull(phone, "phone").trim();
  }

  @Override
  public String contactPhone() {
    return phone;
  }
}