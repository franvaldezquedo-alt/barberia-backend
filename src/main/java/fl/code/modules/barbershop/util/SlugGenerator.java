package fl.code.modules.barbershop.util;

import jakarta.enterprise.context.ApplicationScoped;

import java.text.Normalizer;
import java.util.function.Predicate;

@ApplicationScoped
public class SlugGenerator {

  /**
   * "Admin Barbería El Tío" → "admin-barberia-el-tio".
   * Si ya existe, agrega sufijo: "-2", "-3"...
   */
  public String generarUnico(String texto, int maxLength, Predicate<String> yaExiste) {
    String base = slugify(texto, maxLength);
    String candidato = base;
    int n = 2;
    while (yaExiste.test(candidato)) {
      String sufijo = "-" + n++;
      candidato = recortar(base, maxLength - sufijo.length()) + sufijo;
    }
    return candidato;
  }

  public String slugify(String texto, int maxLength) {
    String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
          .replaceAll("\\p{M}", "");               // quita tildes y la virgulilla de la ñ
    String slug = sinTildes.toLowerCase()
          .replaceAll("[^a-z0-9]+", "-")           // cualquier otro carácter → guion
          .replaceAll("^-+|-+$", "");              // sin guiones en los extremos
    if (slug.length() < 4) {
      slug = (slug + "-barberia").replaceAll("^-", "");
    }
    return recortar(slug, maxLength);
  }

  private String recortar(String s, int max) {
    String r = s.length() > max ? s.substring(0, max) : s;
    return r.replaceAll("-+$", "");
  }
}