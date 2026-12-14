package fl.code.modules.auth.dtos.response;

public record SessionUserResponse(Long id, String username, String name, String role, Long barberiaId) {}