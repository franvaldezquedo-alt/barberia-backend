package fl.code.modules.auth.dtos.response;

public record TokenResponse(String accessToken, String tokenType, long expiresIn, SessionUserResponse user) {}