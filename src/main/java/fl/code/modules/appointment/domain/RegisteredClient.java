package fl.code.modules.appointment.domain;

import fl.code.modules.users.domain.User;

import java.util.Objects;

/**
 * Cliente con cuenta. Sus datos de contacto salen de su usuario, no de la reserva.
 *
 * @param client usuario activo con rol CLIENT
 */
public record RegisteredClient(User client) implements Booker {

  public RegisteredClient {
    Objects.requireNonNull(client, "client");
  }

  @Override
  public String contactPhone() {
    return client.getPhone();
  }
}