package fl.code.modules.appointment.application.code;

import jakarta.enterprise.context.ApplicationScoped;

import java.security.SecureRandom;

/**
 * Códigos aleatorios con el alfabeto Crockford Base32.
 *
 * <ul>
 *   <li>No incluye I, L, O ni U, así no se confunden con 1 y 0 al dictarlos por teléfono.</li>
 *   <li>8 caracteres dan unos 10^12 combinaciones: no se pueden adivinar ni revelan cuántas
 *       citas hay, como pasaba con {@code APT-0001}.</li>
 *   <li>El índice único de {@code code_appointment} es la última garantía ante una colisión.</li>
 * </ul>
 */
@ApplicationScoped
public class RandomAppointmentCodeGenerator implements AppointmentCodeGenerator {

  private static final String PREFIX = "APT-";
  private static final char[] ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();
  private static final int RANDOM_LENGTH = 8;

  private final SecureRandom secureRandom = new SecureRandom();

  @Override
  public String nextCode() {
    StringBuilder code = new StringBuilder(PREFIX.length() + RANDOM_LENGTH).append(PREFIX);
    for (int i = 0; i < RANDOM_LENGTH; i++) {
      code.append(ALPHABET[secureRandom.nextInt(ALPHABET.length)]);
    }
    return code.toString();
  }
}