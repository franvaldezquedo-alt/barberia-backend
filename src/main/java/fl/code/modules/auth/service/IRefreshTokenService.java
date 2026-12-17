package fl.code.modules.auth.service;

import fl.code.modules.auth.service.impl.RefreshTokenService;

public interface IRefreshTokenService {
  RefreshTokenService.Rotation rotate(String raw);
  void revokeSession(String raw);
  void revokeAll(Long userId);
  String issue(Long userId);
}
