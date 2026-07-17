package com.carrental.auth.controller;

import com.carrental.auth.entity.Tenant;
import com.carrental.auth.entity.User;
import com.carrental.auth.entity.UserRole;
import com.carrental.auth.entity.UserTenant;
import com.carrental.auth.repository.TenantRepository;
import com.carrental.auth.repository.UserRepository;
import com.carrental.auth.repository.UserTenantRepository;
import com.carrental.branch.entity.UserBranch;
import com.carrental.branch.repository.UserBranchRepository;
import com.carrental.security.JwtTokenProvider;
import com.carrental.security.PasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserTenantRepository userTenantRepository;

    @Autowired
    private UserBranchRepository userBranchRepository;

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private Tenant tenant;
    private User adminUser;
    private User staffUser;
    private UUID branchId;

    private String adminToken;
    private String staffToken;

    @BeforeEach
    void setUp() {
        // Clean up database
        userBranchRepository.deleteAll();
        userTenantRepository.deleteAll();
        tenantRepository.deleteAll();
        userRepository.deleteAll();

        String hashedPass = passwordService.encode("SecurePassword123!");

        // 1. Create Tenant
        tenant = tenantRepository.save(Tenant.builder()
                .name("Test Tenant")
                .domain("test.rentcar.vn")
                .planTier("STANDARD")
                .isActive(true)
                .build());

        // 2. Create Users
        adminUser = userRepository.save(User.builder()
                .email("admin@test.com")
                .passwordHash(hashedPass)
                .fullName("Tenant Admin")
                .isActive(true)
                .isSuperAdmin(false)
                .build());

        staffUser = userRepository.save(User.builder()
                .email("staff@test.com")
                .passwordHash(hashedPass)
                .fullName("Staff Member")
                .isActive(true)
                .isSuperAdmin(false)
                .build());

        // 3. Create memberships
        userTenantRepository.save(UserTenant.builder()
                .userId(adminUser.getId())
                .tenantId(tenant.getId())
                .role(UserRole.TENANT_ADMIN)
                .build());

        userTenantRepository.save(UserTenant.builder()
                .userId(staffUser.getId())
                .tenantId(tenant.getId())
                .role(UserRole.STAFF)
                .build());

        // 4. Create branch and branch assignment
        branchId = UUID.randomUUID();
        userBranchRepository.save(UserBranch.builder()
                .userId(staffUser.getId())
                .tenantId(tenant.getId())
                .branchId(branchId)
                .build());

        // 5. Generate Auth Tokens
        adminToken = jwtTokenProvider.generateAccessToken(adminUser, tenant.getId(), UserRole.TENANT_ADMIN.name(), List.of());
        staffToken = jwtTokenProvider.generateAccessToken(staffUser, tenant.getId(), UserRole.STAFF.name(), List.of(branchId));
    }

    @Test
    void should_listAccountsSuccessfully_when_tenantAdminRequests() throws Exception {
        mockMvc.perform(get("/api/v1/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[?(@.email == 'admin@test.com')].role").value(1))
                .andExpect(jsonPath("$.data[?(@.email == 'staff@test.com')].role").value(2))
                .andExpect(jsonPath("$.data[?(@.email == 'staff@test.com')].branchIds[0]").value(branchId.toString()));
    }

    @Test
    void should_failWithForbidden_when_nonTenantAdminRequests() throws Exception {
        mockMvc.perform(get("/api/v1/accounts")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void should_failWithBadRequest_when_tenantContextIsMissing() throws Exception {
        // Token without tenant ID
        String badToken = jwtTokenProvider.generateAccessToken(adminUser, null, UserRole.TENANT_ADMIN.name(), List.of());

        mockMvc.perform(get("/api/v1/accounts")
                        .header("Authorization", "Bearer " + badToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Tenant context is required"));
    }
}
