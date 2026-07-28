package com.carrental.auth.controller;

import com.carrental.auth.entity.Tenant;
import com.carrental.auth.entity.User;
import com.carrental.auth.entity.UserRole;
import com.carrental.auth.entity.UserTenant;
import com.carrental.auth.repository.TenantRepository;
import com.carrental.auth.repository.UserRepository;
import com.carrental.auth.repository.UserTenantRepository;
import com.carrental.branch.entity.Branch;
import com.carrental.branch.entity.UserBranch;
import com.carrental.branch.repository.BranchRepository;
import com.carrental.branch.repository.UserBranchRepository;
import com.carrental.security.JwtTokenProvider;
import com.carrental.security.PasswordService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.carrental.auth.dto.CreateAccountRequestDTO;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
    private BranchRepository branchRepository;

    @Autowired
    private PasswordService passwordService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private ObjectMapper objectMapper;

    private Tenant tenant;
    private Tenant otherTenant;
    private User adminUser;
    private User staffUser;
    private User otherTenantUser;
    private UUID branchId;
    private UUID otherTenantBranchId;

    private String adminToken;
    private String staffToken;

    @BeforeEach
    void setUp() {
        // Clean up database in order of dependencies
        userBranchRepository.deleteAll();
        branchRepository.deleteAll();
        userTenantRepository.deleteAll();
        tenantRepository.deleteAll();
        userRepository.deleteAll();

        String hashedPass = passwordService.encode("SecurePassword123!");

        // 1. Create Tenants
        tenant = tenantRepository.save(Tenant.builder()
                .name("Test Tenant")
                .domain("test.rentcar.vn")
                .planTier(com.carrental.auth.entity.PlanTier.BASIC)
                .isActive(true)
                .build());

        otherTenant = tenantRepository.save(Tenant.builder()
                .name("Other Tenant")
                .domain("other.rentcar.vn")
                .planTier(com.carrental.auth.entity.PlanTier.BASIC)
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

        otherTenantUser = userRepository.save(User.builder()
                .email("other@test.com")
                .passwordHash(hashedPass)
                .fullName("Other Tenant User")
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

        userTenantRepository.save(UserTenant.builder()
                .userId(otherTenantUser.getId())
                .tenantId(otherTenant.getId())
                .role(UserRole.STAFF)
                .build());

        // 4. Create branches
        Branch branch = branchRepository.save(Branch.builder()
                .tenantId(tenant.getId())
                .name("Branch A")
                .address("123 Main St")
                .isCentral(true)
                .isActive(true)
                .build());
        branchId = branch.getId();

        Branch otherBranch = branchRepository.save(Branch.builder()
                .tenantId(otherTenant.getId())
                .name("Branch B")
                .address("456 Other St")
                .isCentral(true)
                .isActive(true)
                .build());
        otherTenantBranchId = otherBranch.getId();

        // 5. Create branch assignment
        userBranchRepository.save(UserBranch.builder()
                .userId(staffUser.getId())
                .tenantId(tenant.getId())
                .branchId(branchId)
                .build());

        // 6. Generate Auth Tokens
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

    @Test
    void should_swapRoleAndBranchesSuccessfully_when_tenantAdminRequests() throws Exception {
        com.carrental.auth.dto.RoleSwapRequestDTO body = new com.carrental.auth.dto.RoleSwapRequestDTO(3, List.of(branchId));

        mockMvc.perform(put("/api/v1/accounts/" + staffUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Role and branch assignments updated successfully"));

        // Verify database updates
        UserTenant ut = userTenantRepository.findById(new UserTenant.UserTenantId(staffUser.getId(), tenant.getId())).orElseThrow();
        assertEquals(UserRole.SALE, ut.getRole());

        List<UserBranch> branches = userBranchRepository.findAllByUserIdAndTenantId(staffUser.getId(), tenant.getId());
        assertEquals(1, branches.size());
        assertEquals(branchId, branches.get(0).getBranchId());
    }

    @Test
    void should_failWithForbidden_when_nonTenantAdminRequestsSwap() throws Exception {
        com.carrental.auth.dto.RoleSwapRequestDTO body = new com.carrental.auth.dto.RoleSwapRequestDTO(3, List.of(branchId));

        mockMvc.perform(put("/api/v1/accounts/" + staffUser.getId() + "/role")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void should_failWithBadRequest_when_targetIsTenantAdmin() throws Exception {
        com.carrental.auth.dto.RoleSwapRequestDTO body = new com.carrental.auth.dto.RoleSwapRequestDTO(2, List.of(branchId));

        mockMvc.perform(put("/api/v1/accounts/" + adminUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Cannot modify role or branch assignment of a Tenant Administrator"));
    }

    @Test
    void should_failWithForbidden_when_targetUserBelongsToDifferentTenant() throws Exception {
        com.carrental.auth.dto.RoleSwapRequestDTO body = new com.carrental.auth.dto.RoleSwapRequestDTO(2, List.of(branchId));

        mockMvc.perform(put("/api/v1/accounts/" + otherTenantUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isNotFound()) // ResourceNotFoundException because user is not in current tenant
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void should_failWithForbidden_when_branchBelongsToDifferentTenant() throws Exception {
        com.carrental.auth.dto.RoleSwapRequestDTO body = new com.carrental.auth.dto.RoleSwapRequestDTO(2, List.of(otherTenantBranchId));

        mockMvc.perform(put("/api/v1/accounts/" + staffUser.getId() + "/role")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden()) // TenantAccessDeniedException because branch belongs to other tenant
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("One or more branches do not belong to this tenant"));
    }

    @Test
    void should_toggleAccountStatusSuccessfully_when_tenantAdminRequests() throws Exception {
        com.carrental.auth.dto.LockAccountRequestDTO body = new com.carrental.auth.dto.LockAccountRequestDTO(false);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/accounts/" + staffUser.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Account status updated successfully"));

        // 1. Verify in database
        User user = userRepository.findById(staffUser.getId()).orElseThrow();
        assertFalse(user.isActive());

        mockMvc.perform(get("/api/v1/accounts")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void should_failWithBadRequest_when_adminTogglesSelf() throws Exception {
        com.carrental.auth.dto.LockAccountRequestDTO body = new com.carrental.auth.dto.LockAccountRequestDTO(false);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/accounts/" + adminUser.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Cannot lock your own account"));
    }

    @Test
    void should_failWithForbidden_when_nonTenantAdminRequestsStatusToggle() throws Exception {
        com.carrental.auth.dto.LockAccountRequestDTO body = new com.carrental.auth.dto.LockAccountRequestDTO(false);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch("/api/v1/accounts/" + staffUser.getId() + "/status")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void should_createStaffAccountSuccessfully_when_tenantAdminRequests() throws Exception {
        CreateAccountRequestDTO body = new CreateAccountRequestDTO(
                "newstaff@test.com", "Password123", "New Staff Member", "0987654321", 2, List.of(branchId)
        );

        mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("newstaff@test.com"))
                .andExpect(jsonPath("$.data.fullName").value("New Staff Member"))
                .andExpect(jsonPath("$.data.phone").value("0987654321"))
                .andExpect(jsonPath("$.data.role").value(2))
                .andExpect(jsonPath("$.data.active").value(true))
                .andExpect(jsonPath("$.data.branchIds[0]").value(branchId.toString()));

        // Verify DB state
        User user = userRepository.findByEmail("newstaff@test.com").orElseThrow();
        assertTrue(passwordService.matches("Password123", user.getPasswordHash()));
        
        UserTenant ut = userTenantRepository.findById(new UserTenant.UserTenantId(user.getId(), tenant.getId())).orElseThrow();
        assertEquals(UserRole.STAFF, ut.getRole());

        List<UserBranch> branches = userBranchRepository.findAllByUserIdAndTenantId(user.getId(), tenant.getId());
        assertEquals(1, branches.size());
        assertEquals(branchId, branches.get(0).getBranchId());
    }

    @Test
    void should_createSaleAccountSuccessfully_when_tenantAdminRequests() throws Exception {
        CreateAccountRequestDTO body = new CreateAccountRequestDTO(
                "newsale@test.com", "Password123", "New Sale Member", "0987654321", 3, List.of()
        );

        mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("newsale@test.com"))
                .andExpect(jsonPath("$.data.role").value(3))
                .andExpect(jsonPath("$.data.branchIds.length()").value(0));

        // Verify DB state
        User user = userRepository.findByEmail("newsale@test.com").orElseThrow();
        UserTenant ut = userTenantRepository.findById(new UserTenant.UserTenantId(user.getId(), tenant.getId())).orElseThrow();
        assertEquals(UserRole.SALE, ut.getRole());

        List<UserBranch> branches = userBranchRepository.findAllByUserIdAndTenantId(user.getId(), tenant.getId());
        assertTrue(branches.isEmpty());
    }

    @Test
    void should_failWithForbidden_when_nonTenantAdminRequestsCreation() throws Exception {
        CreateAccountRequestDTO body = new CreateAccountRequestDTO(
                "otherstaff@test.com", "Password123", "New Staff", "0987654321", 2, List.of(branchId)
        );

        mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void should_failWithBadRequest_when_requestBodyIsInvalid() throws Exception {
        // Invalid email format, weak password, invalid phone length, role not 2 or 3
        CreateAccountRequestDTO body = new CreateAccountRequestDTO(
                "bad-email", "simple", "", "12345", 1, List.of()
        );

        mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void should_failWithBadRequest_when_staffAssignedToNoBranches() throws Exception {
        CreateAccountRequestDTO body = new CreateAccountRequestDTO(
                "staff-nobranch@test.com", "Password123", "Staff No Branch", "0987654321", 2, List.of()
        );

        mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Staff account must be assigned to at least one branch"));
    }

    @Test
    void should_failWithBadRequest_when_saleAssignedToBranches() throws Exception {
        CreateAccountRequestDTO body = new CreateAccountRequestDTO(
                "sale-withbranch@test.com", "Password123", "Sale With Branch", "0987654321", 3, List.of(branchId)
        );

        mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Sale account must not be assigned to any branch"));
    }

    @Test
    void should_failWithBadRequest_when_emailAlreadyExistsInTenant() throws Exception {
        CreateAccountRequestDTO body = new CreateAccountRequestDTO(
                "staff@test.com", "Password123", "Duplicate Staff", "0987654321", 2, List.of(branchId)
        );

        mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Account with this email already exists in your organization"));
    }

    @Test
    void should_linkExistingAccount_when_emailExistsInSystemButNotInTenant() throws Exception {
        // user exists under other tenant (otherTenantUser: other@test.com)
        CreateAccountRequestDTO body = new CreateAccountRequestDTO(
                "other@test.com", "Password123", "Other Link", "0987654321", 2, List.of(branchId)
        );

        mockMvc.perform(post("/api/v1/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("other@test.com"))
                .andExpect(jsonPath("$.data.fullName").value("Other Tenant User")) // Name is NOT changed
                .andExpect(jsonPath("$.data.role").value(2));

        // Verify linked mapping
        UserTenant ut = userTenantRepository.findById(new UserTenant.UserTenantId(otherTenantUser.getId(), tenant.getId())).orElseThrow();
        assertEquals(UserRole.STAFF, ut.getRole());
    }
}
