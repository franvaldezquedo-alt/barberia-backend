package fl.code.shared.time;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Expone un {@link Clock} inyectable con la zona horaria del negocio.
 *
 * <p>Los servicios nunca llaman a {@code OffsetDateTime.now()} directamente, sino a
 * {@code OffsetDateTime.now(clock)}. Así en un test puedes fijar la hora:
 *
 * <pre>{@code
 * Clock fixed = Clock.fixed(Instant.parse("2026-12-18T15:00:00Z"), ZoneId.of("America/Lima"));
 * }</pre>
 *
 * <p>Además, {@code clock.getZone()} da la zona para convertir fechas locales
 * (por ejemplo "citas del 18/12") a rangos de tiempo exactos.
 */
@ApplicationScoped
public class ClockProducer {

  @Produces
  @Singleton
  public Clock clock(
        @ConfigProperty(name = "app.time-zone", defaultValue = "America/Lima") ZoneId zoneId) {
    return Clock.system(zoneId);
  }
}