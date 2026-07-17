package com.carrental.auth.service;

import com.carrental.auth.dto.*;
import com.carrental.auth.entity.*;
import com.carrental.auth.repository.*;
import com.carrental.branch.entity.UserBranch;
import com.carrental.branch.repository.UserBranchRepository;
import com.carrental.common.exception.TenantAccessDeniedException;
import com.carrental.security.JwtTokenProvider;
import com.carrental.security.PasswordService;
import com.carrental.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private TenantRepository tenantRepository;
    @Mock private UserTenantRepository userTenantRepository;
    @Mock private UserBranchRepository userBranchRepository;

    private PasswordService passwordService;
    private JwtTokenProvider jwtTokenProvider;
    private TokenService tokenService;

    private AuthService authService;
    private User superAdmin;
    private User normalUser;

    private final String rawPassword = "Password123!";
    private String hashedPass;

    @BeforeEach
    void setUp() {
        passwordService = new PasswordService();
        tokenService = new TokenService();
        jwtTokenProvider = new JwtTokenProvider();
        
        // Inject values to jwtTokenProvider
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtSecret", "Y2FyLXJlbnRhbC1zYWFzLXZlcnktbG9uZy1zZWNyZXQta2V5LWZvci1qd3Qtc2lnbmluZy1oczI1Ng==");
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtExpirationMs", 900000L);
        ReflectionTestUtils.setField(jwtTokenProvider, "jwtRefreshExpirationMs", 604800000L);

        authService = new AuthService(
                userRepository, tenantRepository, userTenantRepository,
                userBranchRepository, passwordService, jwtTokenProvider, tokenService
        );

        hashedPass = passwordService.encode(rawPassword);

        superAdmin = User.builder()
                .id(UUID.randomUUID())
                .email("super@saas.com")
                .passwordHash(hashedPass)
                .fullName("Super Admin")
                .isActive(true)
                .isSuperAdmin(true)
                .build();

        normalUser = User.builder()
                .id(UUID.randomUUID())
                .email("user@rentcar.vn")
                .passwordHash(hashedPass)
                .fullName("Normal User")
                .isActive(true)
                .isSuperAdmin(false)
                .build();
    }

    @Test
    void should_authenticateSuperAdminImmediately_when_superAdminCredentialsGiven() {
        LoginRequest req = new LoginRequest("super@saas.com", rawPassword);
        when(userRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(superAdmin));

        LoginResponse resp = authService.login(req);

        assertNotNull(resp);
        assertNotNull(resp.getAccessToken(), "Should generate access token");
        assertFalse(resp.isRequiresTenantSelection());
        assertEquals(superAdmin.getEmail(), resp.getUser().getEmail());
    }

    @Test
    void should_throwBadCredentialsException_when_passwordIsIncorrect() {
        LoginRequest req = new LoginRequest("user@rentcar.vn", "WrongPassword!");
        when(userRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(normalUser));

        assertThrows(BadCredentialsException.class, () -> authService.login(req));
    }

    @Test
    void should_autoSelectTenant_when_userBelongsToExactlyOneTenant() {
        LoginRequest req = new LoginRequest("user@rentcar.vn", rawPassword);
        UUID tenantId = UUID.randomUUID();
        Tenant tenant = Tenant.builder()
                .id(tenantId)
                .name("Single Tenant")
                .isActive(true)
                .build();

        UserTenant membership = UserTenant.builder()
                .userId(normalUser.getId())
                .tenantId(tenantId)
                .role(UserRole.TENANT_ADMIN)
                .build();

        UserBranch branch = UserBranch.builder()
                .userId(normalUser.getId())
                .tenantId(tenantId)
                .branchId(UUID.randomUUID())
                .build();

        when(userRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(normalUser));
        when(userTenantRepository.findAllByUserId(normalUser.getId())).thenReturn(List.of(membership));
        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenant));
        when(userBranchRepository.findAllByUserIdAndTenantId(normalUser.getId(), tenantId)).thenReturn(List.of(branch));

        LoginResponse resp = authService.login(req);

        assertNotNull(resp);
        assertNotNull(resp.getAccessToken(), "Should generate token");
        assertFalse(resp.isRequiresTenantSelection());
        assertEquals(tenantId, resp.getSelectedTenant().getId());
    }

    @Test
    void should_requireTenantSelection_when_userBelongsToMultipleTenants() {
        LoginRequest req = new LoginRequest("user@rentcar.vn", rawPassword);
        UUID t1Id = UUID.randomUUID();
        UUID t2Id = UUID.randomUUID();

        Tenant t1 = Tenant.builder().id(t1Id).name("Tenant 1").isActive(true).build();
        Tenant t2 = Tenant.builder().id(t2Id).name("Tenant 2").isActive(true).build();

        UserTenant m1 = UserTenant.builder().userId(normalUser.getId()).tenantId(t1Id).role(UserRole.STAFF).build();
        UserTenant m2 = UserTenant.builder().userId(normalUser.getId()).tenantId(t2Id).role(UserRole.SALE).build();

        when(userRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(normalUser));
        when(userTenantRepository.findAllByUserId(normalUser.getId())).thenReturn(List.of(m1, m2));
        when(tenantRepository.findById(t1Id)).thenReturn(Optional.of(t1));
        when(tenantRepository.findById(t2Id)).thenReturn(Optional.of(t2));

        LoginResponse resp = authService.login(req);

        assertNotNull(resp);
        assertTrue(resp.isRequiresTenantSelection());
        assertNull(resp.getAccessToken());
        assertEquals(2, resp.getTenants().size());
    }

    @Test
    void should_throwTenantAccessDeniedException_when_userHasNoTenant() {
        LoginRequest req = new LoginRequest("user@rentcar.vn", rawPassword);
        when(userRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(normalUser));
        when(userTenantRepository.findAllByUserId(normalUser.getId())).thenReturn(Collections.emptyList());

        assertThrows(TenantAccessDeniedException.class, () -> authService.login(req));
    }
}
