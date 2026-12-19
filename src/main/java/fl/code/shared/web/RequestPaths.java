package fl.code.shared.web;

import jakarta.ws.rs.core.UriInfo;

/** Utilidades sobre la URL de la petición. */
final class RequestPaths {

  private RequestPaths() {
  }

  /**
   * Ruta de la petición sin query string, para no devolver ni registrar
   * datos sensibles que puedan venir en los parámetros.
   */
  static String of(UriInfo uriInfo) {
    return uriInfo.getRequestUri().getPath();
  }
}