package fl.code.modules.auth.dtos.response;

import lombok.Builder;

@Builder
public record TokenResponse(String accessToken) {}