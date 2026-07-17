package com.carrental.auth.service;

import com.carrental.auth.dto.AccountResponseDTO;
import com.carrental.auth.entity.User;
import com.carrental.auth.entity.UserRole;
import com.carrental.auth.entity.UserTenant;
import com.carrental.auth.repository.UserRepository;
import com.carrental.auth.repository.UserTenantRepository;
import com.carrental.branch.entity.UserBranch;
import com.carrental.branch.repository.UserBranchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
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

    private AccountManagementService accountManagementService;

    @BeforeEach
    void setUp() {
        accountManagementService = new AccountManagementService(
                userRepository,
                userTenantRepository,
                userBranchRepository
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
}
