package com.carrental.auth.service;

import com.carrental.auth.dto.AccountResponseDTO;
import com.carrental.auth.dto.RoleSwapRequestDTO;
import com.carrental.auth.entity.User;
import com.carrental.auth.entity.UserRole;
import com.carrental.auth.entity.UserTenant;
import com.carrental.auth.repository.UserRepository;
import com.carrental.auth.repository.UserTenantRepository;
import com.carrental.branch.entity.Branch;
import com.carrental.branch.entity.UserBranch;
import com.carrental.branch.repository.BranchRepository;
import com.carrental.branch.repository.UserBranchRepository;
import com.carrental.common.exception.InvalidOperationException;
import com.carrental.common.exception.ResourceNotFoundException;
import com.carrental.common.exception.TenantAccessDeniedException;
import com.carrental.common.exception.BadRequestException;
import com.carrental.auth.dto.CreateAccountRequestDTO;
import com.carrental.security.PasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountManagementServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserTenantRepository userTenantRepository;

    @Mock
    private UserBranchRepository userBranchRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private PasswordService passwordService;

    private AccountManagementService accountManagementService;

    @BeforeEach
    void setUp() {
        accountManagementService = new AccountManagementService(
                userRepository,
                userTenantRepository,
                userBranchRepository,
                branchRepository,
                passwordService
        );
    }

    @Test
    void should_returnMappedAccountsSuccessfully() {
        UUID tenantId = UUID.randomUUID();
        UUID user1Id = UUID.randomUUID();
        UUID user2Id = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();

        UserTenant ut1 = UserTenant.builder().userId(user1Id).tenantId(tenantId).role(UserRole.TENANT_ADMIN).build();
        UserTenant ut2 = UserTenant.builder().userId(user2Id).tenantId(tenantId).role(UserRole.STAFF).build();

        User u1 = User.builder().id(user1Id).email("admin@test.com").fullName("Admin User").isActive(true).build();
        User u2 = User.builder().id(user2Id).email("staff@test.com").fullName("Staff User").isActive(true).build();

        UserBranch ub = UserBranch.builder().userId(user2Id).tenantId(tenantId).branchId(branchId).build();

        when(userTenantRepository.findAllByTenantId(tenantId)).thenReturn(List.of(ut1, ut2));
        when(userRepository.findAllById(anyList())).thenReturn(List.of(u1, u2));
        when(userBranchRepository.findAllByTenantId(tenantId)).thenReturn(List.of(ub));

        List<AccountResponseDTO> result = accountManagementService.listAccounts(tenantId);

        assertNotNull(result);
        assertEquals(2, result.size());

        AccountResponseDTO adminDTO = result.stream().filter(a -> a.getUserId().equals(user1Id)).findFirst().orElseThrow();
        assertEquals("Admin User", adminDTO.getFullName());
        assertEquals("admin@test.com", adminDTO.getEmail());
        assertEquals(1, adminDTO.getRole());
        assertTrue(adminDTO.getBranchIds().isEmpty());

        AccountResponseDTO staffDTO = result.stream().filter(a -> a.getUserId().equals(user2Id)).findFirst().orElseThrow();
        assertEquals("Staff User", staffDTO.getFullName());
        assertEquals(2, staffDTO.getRole());
        assertEquals(1, staffDTO.getBranchIds().size());
        assertEquals(branchId, staffDTO.getBranchIds().get(0));
    }

    @Test
    void should_returnEmptyList_when_noMembershipsExist() {
        UUID tenantId = UUID.randomUUID();
        when(userTenantRepository.findAllByTenantId(tenantId)).thenReturn(Collections.emptyList());

        List<AccountResponseDTO> result = accountManagementService.listAccounts(tenantId);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verifyNoInteractions(userRepository, userBranchRepository);
    }

    @Test
    void should_throwIllegalArgumentException_when_tenantIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> accountManagementService.listAccounts(null));
    }

    @Test
    void should_swapRoleAndBranchesSuccessfully_when_roleIsStaffWithBranches() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        UUID branch1 = UUID.randomUUID();
        UUID branch2 = UUID.randomUUID();

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.SALE)
                .build();

        Branch b1 = Branch.builder().id(branch1).tenantId(tenantId).build();
        Branch b2 = Branch.builder().id(branch2).tenantId(tenantId).build();

        RoleSwapRequestDTO request = new RoleSwapRequestDTO(2, List.of(branch1, branch2));

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));
        when(branchRepository.findAllByTenantId(tenantId)).thenReturn(List.of(b1, b2));

        accountManagementService.swapRoleAndBranches(tenantId, targetUserId, request);

        assertEquals(UserRole.STAFF, ut.getRole());
        verify(userTenantRepository).save(ut);
        verify(userBranchRepository).deleteAllByUserIdAndTenantId(targetUserId, tenantId);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<UserBranch>> branchCaptor = ArgumentCaptor.forClass(List.class);
        verify(userBranchRepository).saveAll(branchCaptor.capture());
        List<UserBranch> savedBranches = branchCaptor.getValue();
        assertEquals(2, savedBranches.size());
        assertTrue(savedBranches.stream().anyMatch(b -> b.getBranchId().equals(branch1)));
        assertTrue(savedBranches.stream().anyMatch(b -> b.getBranchId().equals(branch2)));
    }

    @Test
    void should_swapRoleAndBranchesSuccessfully_when_roleIsSaleWithNoBranches() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.STAFF)
                .build();

        RoleSwapRequestDTO request = new RoleSwapRequestDTO(3, List.of());

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));

        accountManagementService.swapRoleAndBranches(tenantId, targetUserId, request);

        assertEquals(UserRole.SALE, ut.getRole());
        verify(userTenantRepository).save(ut);
        verify(userBranchRepository).deleteAllByUserIdAndTenantId(targetUserId, tenantId);
        verify(userBranchRepository, never()).saveAll(anyList());
    }

    @Test
    void should_throwBadRequestException_when_swapToStaffWithoutBranches() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        RoleSwapRequestDTO request = new RoleSwapRequestDTO(2, List.of());

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.SALE)
                .build();

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));

        assertThrows(BadRequestException.class, () ->
                accountManagementService.swapRoleAndBranches(tenantId, targetUserId, request));
    }

    @Test
    void should_throwBadRequestException_when_swapToSaleWithBranches() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        RoleSwapRequestDTO request = new RoleSwapRequestDTO(3, List.of(branchId));

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.STAFF)
                .build();

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));

        assertThrows(BadRequestException.class, () ->
                accountManagementService.swapRoleAndBranches(tenantId, targetUserId, request));
    }

    @Test
    void should_throwInvalidOperationException_when_targetIsTenantAdmin() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        RoleSwapRequestDTO request = new RoleSwapRequestDTO(2, List.of());

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.TENANT_ADMIN)
                .build();

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));

        assertThrows(InvalidOperationException.class, () ->
                accountManagementService.swapRoleAndBranches(tenantId, targetUserId, request));
    }

    @Test
    void should_throwInvalidOperationException_when_newRoleIsTenantAdmin() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        RoleSwapRequestDTO request = new RoleSwapRequestDTO(1, List.of());

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.STAFF)
                .build();

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));

        assertThrows(InvalidOperationException.class, () ->
                accountManagementService.swapRoleAndBranches(tenantId, targetUserId, request));
    }

    @Test
    void should_throwTenantAccessDeniedException_when_branchesDoNotBelongToTenant() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        UUID otherTenantBranch = UUID.randomUUID();

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.SALE)
                .build();

        Branch b1 = Branch.builder().id(UUID.randomUUID()).tenantId(tenantId).build();
        RoleSwapRequestDTO request = new RoleSwapRequestDTO(2, List.of(otherTenantBranch));

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));
        when(branchRepository.findAllByTenantId(tenantId)).thenReturn(List.of(b1));

        assertThrows(TenantAccessDeniedException.class, () ->
                accountManagementService.swapRoleAndBranches(tenantId, targetUserId, request));
    }

    @Test
    void should_toggleAccountStatusSuccessfully() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        com.carrental.auth.dto.LockAccountRequestDTO request = new com.carrental.auth.dto.LockAccountRequestDTO(false);

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.STAFF)
                .build();

        User targetUser = User.builder()
                .id(targetUserId)
                .email("staff@test.com")
                .isActive(true)
                .build();

        // Mock current authenticated user as someone else (different email)
        org.springframework.security.core.Authentication auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("admin@test.com");
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(auth);

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(targetUser));

        try {
            accountManagementService.toggleAccountStatus(tenantId, targetUserId, request);
            assertFalse(targetUser.isActive());
            verify(userRepository).save(targetUser);
        } finally {
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
        }
    }

    @Test
    void should_throwInvalidOperationException_when_lockingSelf() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        com.carrental.auth.dto.LockAccountRequestDTO request = new com.carrental.auth.dto.LockAccountRequestDTO(false);

        UserTenant ut = UserTenant.builder()
                .userId(targetUserId)
                .tenantId(tenantId)
                .role(UserRole.TENANT_ADMIN)
                .build();

        User currentUser = User.builder()
                .id(targetUserId)
                .email("admin@test.com")
                .isActive(true)
                .build();

        org.springframework.security.core.Authentication auth = mock(org.springframework.security.core.Authentication.class);
        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getName()).thenReturn("admin@test.com");
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(auth);

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.of(ut));
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(currentUser));

        try {
            assertThrows(InvalidOperationException.class, () ->
                    accountManagementService.toggleAccountStatus(tenantId, targetUserId, request));
        } finally {
            org.springframework.security.core.context.SecurityContextHolder.clearContext();
        }
    }

    @Test
    void should_throwResourceNotFoundException_when_userNotInTenant() {
        UUID tenantId = UUID.randomUUID();
        UUID targetUserId = UUID.randomUUID();
        com.carrental.auth.dto.LockAccountRequestDTO request = new com.carrental.auth.dto.LockAccountRequestDTO(false);

        when(userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId)))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                accountManagementService.toggleAccountStatus(tenantId, targetUserId, request));
    }

    @Test
    void should_createStaffAccountSuccessfully() {
        UUID tenantId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        CreateAccountRequestDTO request = new CreateAccountRequestDTO(
                "newstaff@test.com", "password123", "New Staff", "0987654321", 2, List.of(branchId)
        );

        Branch branch = Branch.builder().id(branchId).tenantId(tenantId).build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(branchRepository.findAllByTenantId(tenantId)).thenReturn(List.of(branch));
        when(passwordService.encode("password123")).thenReturn("hashedPassword");
        
        // Mock save user to return user with ID
        UUID generatedUserId = UUID.randomUUID();
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            return User.builder()
                    .id(generatedUserId)
                    .email(u.getEmail())
                    .fullName(u.getFullName())
                    .phone(u.getPhone())
                    .isActive(u.isActive())
                    .passwordHash(u.getPasswordHash())
                    .build();
        });

        AccountResponseDTO response = accountManagementService.createAccount(tenantId, request);

        assertNotNull(response);
        assertEquals(generatedUserId, response.getUserId());
        assertEquals("newstaff@test.com", response.getEmail());
        assertEquals(2, response.getRole());
        assertEquals(1, response.getBranchIds().size());
        assertEquals(branchId, response.getBranchIds().get(0));

        verify(userRepository).save(any(User.class));
        verify(userTenantRepository).save(any(UserTenant.class));
        verify(userBranchRepository).saveAll(anyList());
    }

    @Test
    void should_createSaleAccountSuccessfully() {
        UUID tenantId = UUID.randomUUID();
        CreateAccountRequestDTO request = new CreateAccountRequestDTO(
                "newsale@test.com", "password123", "New Sale", "0987654321", 3, List.of()
        );

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(passwordService.encode("password123")).thenReturn("hashedPassword");
        
        UUID generatedUserId = UUID.randomUUID();
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            return User.builder()
                    .id(generatedUserId)
                    .email(u.getEmail())
                    .fullName(u.getFullName())
                    .phone(u.getPhone())
                    .isActive(u.isActive())
                    .passwordHash(u.getPasswordHash())
                    .build();
        });

        AccountResponseDTO response = accountManagementService.createAccount(tenantId, request);

        assertNotNull(response);
        assertEquals(generatedUserId, response.getUserId());
        assertEquals("newsale@test.com", response.getEmail());
        assertEquals(3, response.getRole());
        assertTrue(response.getBranchIds().isEmpty());

        verify(userRepository).save(any(User.class));
        verify(userTenantRepository).save(any(UserTenant.class));
        verify(userBranchRepository, never()).saveAll(anyList());
    }

    @Test
    void should_throwBadRequestException_when_emailAlreadyExistsInTenant() {
        UUID tenantId = UUID.randomUUID();
        UUID existingUserId = UUID.randomUUID();
        CreateAccountRequestDTO request = new CreateAccountRequestDTO(
                "exist@test.com", "password123", "Existing", "0987654321", 3, List.of()
        );

        User existingUser = User.builder().id(existingUserId).email("exist@test.com").build();
        UserTenant ut = UserTenant.builder().userId(existingUserId).tenantId(tenantId).build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existingUser));
        when(userTenantRepository.findById(new UserTenant.UserTenantId(existingUserId, tenantId))).thenReturn(Optional.of(ut));

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                accountManagementService.createAccount(tenantId, request));
        assertEquals("Account with this email already exists in your organization", ex.getMessage());
    }

    @Test
    void should_linkExistingAccount_when_emailExistsInSystemButNotInTenant() {
        UUID tenantId = UUID.randomUUID();
        UUID existingUserId = UUID.randomUUID();
        UUID branchId = UUID.randomUUID();
        CreateAccountRequestDTO request = new CreateAccountRequestDTO(
                "exist@test.com", "password123", "Existing", "0987654321", 2, List.of(branchId)
        );

        User existingUser = User.builder().id(existingUserId).email("exist@test.com").isActive(true).fullName("Original Name").phone("0123456789").build();
        Branch branch = Branch.builder().id(branchId).tenantId(tenantId).build();

        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(existingUser));
        when(userTenantRepository.findById(new UserTenant.UserTenantId(existingUserId, tenantId))).thenReturn(Optional.empty());
        when(branchRepository.findAllByTenantId(tenantId)).thenReturn(List.of(branch));

        AccountResponseDTO response = accountManagementService.createAccount(tenantId, request);

        assertNotNull(response);
        assertEquals(existingUserId, response.getUserId());
        assertEquals("exist@test.com", response.getEmail());
        assertEquals(2, response.getRole());
        assertEquals(1, response.getBranchIds().size());

        // Password service and user save should NOT be called
        verify(passwordService, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
        
        // Link mapping should be created
        verify(userTenantRepository).save(any(UserTenant.class));
        verify(userBranchRepository).saveAll(anyList());
    }

    @Test
    void should_throwBadRequestException_when_staffAssignedToNoBranches() {
        UUID tenantId = UUID.randomUUID();
        CreateAccountRequestDTO request = new CreateAccountRequestDTO(
                "staff@test.com", "password123", "Staff", "0987654321", 2, List.of()
        );

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                accountManagementService.createAccount(tenantId, request));
        assertEquals("Staff account must be assigned to at least one branch", ex.getMessage());
    }

    @Test
    void should_throwBadRequestException_when_saleAssignedToBranches() {
        UUID tenantId = UUID.randomUUID();
        CreateAccountRequestDTO request = new CreateAccountRequestDTO(
                "sale@test.com", "password123", "Sale", "0987654321", 3, List.of(UUID.randomUUID())
        );

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                accountManagementService.createAccount(tenantId, request));
        assertEquals("Sale account must not be assigned to any branch", ex.getMessage());
    }

    @Test
    void should_throwTenantAccessDeniedException_when_branchDoesNotBelongToTenant() {
        UUID tenantId = UUID.randomUUID();
        UUID unownedBranchId = UUID.randomUUID();
        CreateAccountRequestDTO request = new CreateAccountRequestDTO(
                "staff@test.com", "password123", "Staff", "0987654321", 2, List.of(unownedBranchId)
        );

        Branch ownedBranch = Branch.builder().id(UUID.randomUUID()).tenantId(tenantId).build();

        when(branchRepository.findAllByTenantId(tenantId)).thenReturn(List.of(ownedBranch));

        assertThrows(TenantAccessDeniedException.class, () ->
                accountManagementService.createAccount(tenantId, request));
    }
}
