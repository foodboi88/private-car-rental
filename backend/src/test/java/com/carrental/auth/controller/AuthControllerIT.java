package com.carrental.auth.controller;

import com.carrental.auth.dto.*;
import com.carrental.auth.entity.*;
import com.carrental.auth.repository.*;
import com.carrental.branch.entity.UserBranch;
import com.carrental.branch.repository.UserBranchRepository;
import com.carrental.security.PasswordService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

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

    private User superAdmin;
    private User singleTenantUser;
    private User multiTenantUser;

    private Tenant tenantA;
    private Tenant tenantB;

    private final String rawPassword = "SecurePassword123!";

    @BeforeEach
    void setUp() {
        // Clean up database
        userBranchRepository.deleteAll();
        userTenantRepository.deleteAll();
        tenantRepository.deleteAll();
        userRepository.deleteAll();

        String hashedPass = passwordService.encode(rawPassword);

        // 1. Create Tenants
        tenantA = tenantRepository.save(Tenant.builder()
                .name("Company A")
                .domain("comp-a.rentcar.vn")
                .planTier(com.carrental.auth.entity.PlanTier.BASIC)
                .isActive(true)
                .build());

        tenantB = tenantRepository.save(Tenant.builder()
                .name("Company B")
                .domain("comp-b.rentcar.vn")
                .planTier(com.carrental.auth.entity.PlanTier.BASIC)
                .isActive(true)
                .build());

        // 2. Create Users
        superAdmin = userRepository.save(User.builder()
                .email("superadmin@saas.com")
                .passwordHash(hashedPass)
                .fullName("System Super Admin")
                .isActive(true)
                .isSuperAdmin(true)
                .build());

        singleTenantUser = userRepository.save(User.builder()
                .email("user1@company-a.com")
                .passwordHash(hashedPass)
                .fullName("Staff A")
                .isActive(true)
                .isSuperAdmin(false)
                .build());

        multiTenantUser = userRepository.save(User.builder()
                .email("manager@saas-partners.com")
                .passwordHash(hashedPass)
                .fullName("Partner Manager")
                .isActive(true)
                .isSuperAdmin(false)
                .build());

        // 3. Create memberships
        userTenantRepository.save(UserTenant.builder()
                .userId(singleTenantUser.getId())
                .tenantId(tenantA.getId())
                .role(UserRole.STAFF)
                .build());

        userTenantRepository.save(UserTenant.builder()
                .userId(multiTenantUser.getId())
                .tenantId(tenantA.getId())
                .role(UserRole.SALE)
                .build());

        userTenantRepository.save(UserTenant.builder()
                .userId(multiTenantUser.getId())
                .tenantId(tenantB.getId())
                .role(UserRole.TENANT_ADMIN)
                .build());

        // 4. Create branch assignments
        userBranchRepository.save(UserBranch.builder()
                .userId(singleTenantUser.getId())
                .tenantId(tenantA.getId())
                .branchId(UUID.randomUUID())
                .build());
    }

    @Test
    void should_loginSuperAdminSuccessfully_without_tenantSelection() throws Exception {
        LoginRequest req = new LoginRequest("superadmin@saas.com", rawPassword);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refresh_token"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.requiresTenantSelection").value(false))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.selectedTenant").isEmpty());
    }

    @Test
    void should_loginSingleTenantUserSuccessfully_and_autoSelectTenant() throws Exception {
        LoginRequest req = new LoginRequest("user1@company-a.com", rawPassword);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refresh_token"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.requiresTenantSelection").value(false))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.selectedTenant.id").value(tenantA.getId().toString()))
                .andExpect(jsonPath("$.data.selectedTenant.role").value("STAFF"));
    }

    @Test
    void should_requireTenantSelection_when_multiTenantUserLogsIn() throws Exception {
        LoginRequest req = new LoginRequest("manager@saas-partners.com", rawPassword);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refresh_token"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.requiresTenantSelection").value(true))
                .andExpect(jsonPath("$.data.accessToken").isEmpty())
                .andExpect(jsonPath("$.data.tenants.length()").value(2));
    }

    @Test
    void should_authenticateTenantSuccessfully_when_validTenantSelected() throws Exception {
        // Step 1: Initial Login to get the refresh token cookie
        LoginRequest req = new LoginRequest("manager@saas-partners.com", rawPassword);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        Cookie refreshTokenCookie = loginResult.getResponse().getCookie("refresh_token");
        assertNotNull(refreshTokenCookie, "Should return a refresh token cookie");

        // Step 2: Select Tenant B
        SelectTenantRequest selectReq = new SelectTenantRequest(tenantB.getId());

        mockMvc.perform(post("/api/auth/select-tenant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(selectReq))
                        .cookie(refreshTokenCookie))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("refresh_token"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.selectedTenant.id").value(tenantB.getId().toString()))
                .andExpect(jsonPath("$.data.selectedTenant.role").value("TENANT_ADMIN"));
    }

    @Test
    void should_failTenantSelection_when_userHasNoAccessToTenant() throws Exception {
        // Step 1: Initial Login to get cookie
        LoginRequest req = new LoginRequest("user1@company-a.com", rawPassword);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();

        Cookie refreshTokenCookie = loginResult.getResponse().getCookie("refresh_token");
        assertNotNull(refreshTokenCookie);

        // Step 2: Try to select Tenant B (which User 1 does NOT belong to)
        SelectTenantRequest selectReq = new SelectTenantRequest(tenantB.getId());

        mockMvc.perform(post("/api/auth/select-tenant")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(selectReq))
                        .cookie(refreshTokenCookie))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }
}
