package fl.code.modules.barbershop.dtos.response;

public record BarberiaConfigResponse(
      Long id,
      String nombre,
      String slug,
      String direccion,
      String whatsapp,
      String yapeNumero,
      String yapeTitular,
      Short porcentajeAdelanto,
      Short minutosParaPagar,
      Short intervaloMin,
      String estado,
      boolean configuracionCompleta
) {}