package com.carrental.security;

import com.carrental.auth.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private User testUser;
    private UUID tenantId;
    private List<UUID> branchIds;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider();
        // Inject secret and expiration times
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "Y2FyLXJlbnRhbC1zYWFzLXZlcnktbG9uZy1zZWNyZXQta2V5LWZvci1qd3Qtc2lnbmluZy1oczI1Ng==");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 900000L); // 15 mins
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtRefreshExpirationMs", 604800000L); // 7 days

        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("test@rentcar.vn")
                .fullName("Test User")
                .isSuperAdmin(false)
                .build();

        tenantId = UUID.randomUUID();
        branchIds = List.of(UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void should_generateAccessTokenAndExtractClaimsCorrectly_when_validClaimsProvided() {
        String token = jwtTokenProvider.generateAccessToken(testUser, tenantId, "TENANT_ADMIN", branchIds);
        
        assertNotNull(token, "Access token should not be null");
        assertTrue(jwtTokenProvider.validateToken(token), "Generated token should be valid");

        Claims claims = jwtTokenProvider.getClaims(token);
        assertEquals(testUser.getEmail(), claims.getSubject(), "Subject should match user email");
        assertEquals(tenantId.toString(), claims.get("tenant_id", String.class), "Tenant ID claim should match");
        assertEquals("TENANT_ADMIN", claims.get("role", String.class), "Role claim should match");
        
        List<?> extractedBranchIds = claims.get("branch_ids", List.class);
        assertNotNull(extractedBranchIds, "Branch IDs claim should not be null");
        assertEquals(2, extractedBranchIds.size(), "Should have exactly 2 branch IDs");
    }

    @Test
    void should_generateRefreshTokenCorrectly_when_userProvided() {
        String token = jwtTokenProvider.generateRefreshToken(testUser);
        
        assertNotNull(token, "Refresh token should not be null");
        assertTrue(jwtTokenProvider.validateToken(token), "Generated refresh token should be valid");

        Claims claims = jwtTokenProvider.getClaims(token);
        assertEquals(testUser.getEmail(), claims.getSubject(), "Subject should match user email");
        assertNull(claims.get("tenant_id"), "Refresh token should not contain tenant details");
    }

    @Test
    void should_returnFalse_when_tokenIsInvalid() {
        assertFalse(jwtTokenProvider.validateToken("invalid-token-string"));
    }
}
