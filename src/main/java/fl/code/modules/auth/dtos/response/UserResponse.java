package fl.code.modules.auth.dtos.response;

public record UserResponse(Long id, String username, String mail, String name, String role, Boolean active) {
}
