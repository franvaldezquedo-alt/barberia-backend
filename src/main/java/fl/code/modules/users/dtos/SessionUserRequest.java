package fl.code.modules.users.dtos;

public record SessionUserRequest(Long id, String username, String name, String role, Long barberiaId) {
}
