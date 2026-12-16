package fl.code.modules.auth.dtos.response;

import lombok.Builder;

@Builder
public record SessionUserResponse(Long id, String username, String name, String role, Long barberiaId) {}