package com.carrental.security;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenService {

    // Map storing Active Refresh Token -> User ID
    private final Map<String, UUID> activeRefreshTokens = new ConcurrentHashMap<>();

    public void saveRefreshToken(UUID userId, String token) {
        if (token != null && userId != null) {
            activeRefreshTokens.put(token, userId);
        }
    }

    public boolean validateRefreshToken(String token) {
        if (token == null) return false;
        return activeRefreshTokens.containsKey(token);
    }

    public UUID getUserIdFromRefreshToken(String token) {
        if (token == null) return null;
        return activeRefreshTokens.get(token);
    }

    public void invalidateRefreshToken(String token) {
        if (token != null) {
            activeRefreshTokens.remove(token);
        }
    }

    public void invalidateAllUserTokens(UUID userId) {
        if (userId != null) {
            activeRefreshTokens.entrySet().removeIf(entry -> entry.getValue().equals(userId));
        }
    }
}
