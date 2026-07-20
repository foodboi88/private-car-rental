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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AccountManagementService {

    private final UserRepository userRepository;
    private final UserTenantRepository userTenantRepository;
    private final UserBranchRepository userBranchRepository;
    private final BranchRepository branchRepository;
    private final PasswordService passwordService;

    public AccountManagementService(UserRepository userRepository,
                                    UserTenantRepository userTenantRepository,
                                    UserBranchRepository userBranchRepository,
                                    BranchRepository branchRepository,
                                    PasswordService passwordService) {
        this.userRepository = userRepository;
        this.userTenantRepository = userTenantRepository;
        this.userBranchRepository = userBranchRepository;
        this.branchRepository = branchRepository;
        this.passwordService = passwordService;
    }

    @Transactional
    public AccountResponseDTO createAccount(UUID tenantId, CreateAccountRequestDTO request) {
        // 1. Validate Role & Branch constraints first
        UserRole role = UserRole.fromValue(request.getRole());
        List<UUID> branchIds = request.getBranchIds();
        List<UUID> distinctBranchIds = branchIds == null ? List.of() : branchIds.stream().distinct().toList();

        if (role == UserRole.STAFF) {
            if (distinctBranchIds.isEmpty()) {
                throw new BadRequestException("Staff account must be assigned to at least one branch");
            }
        } else if (role == UserRole.SALE) {
            if (!distinctBranchIds.isEmpty()) {
                throw new BadRequestException("Sale account must not be assigned to any branch");
            }
        }

        // 2. Validate branch ownership (must all belong to the active tenant)
        if (!distinctBranchIds.isEmpty()) {
            List<Branch> tenantBranches = branchRepository.findAllByTenantId(tenantId);
            Set<UUID> tenantBranchIds = tenantBranches.stream()
                    .map(Branch::getId)
                    .collect(Collectors.toSet());

            if (!tenantBranchIds.containsAll(distinctBranchIds)) {
                throw new TenantAccessDeniedException("One or more branches do not belong to this tenant");
            }
        }

        // 3. Check if email already exists
        Optional<User> existingUserOpt = userRepository.findByEmail(request.getEmail());
        final User targetUser;

        if (existingUserOpt.isPresent()) {
            targetUser = existingUserOpt.get();
            // Check if already associated with this tenant
            boolean alreadyAssociated = userTenantRepository.findById(new UserTenant.UserTenantId(targetUser.getId(), tenantId)).isPresent();
            if (alreadyAssociated) {
                throw new BadRequestException("Account with this email already exists in your organization");
            }
        } else {
            // Create and Save new User Entity
            String encodedPassword = passwordService.encode(request.getPassword());
            User newUser = User.builder()
                    .email(request.getEmail())
                    .passwordHash(encodedPassword)
                    .fullName(request.getFullName())
                    .phone(request.getPhone())
                    .isActive(true)
                    .isSuperAdmin(false)
                    .build();
            targetUser = userRepository.save(newUser);
        }

        // 4. Create and Save UserTenant Relationship
        UserTenant userTenant = UserTenant.builder()
                .userId(targetUser.getId())
                .tenantId(tenantId)
                .role(role)
                .build();
        userTenantRepository.save(userTenant);

        // 5. Save UserBranch Mappings (STAFF only)
        if (role == UserRole.STAFF) {
            List<UserBranch> userBranches = distinctBranchIds.stream()
                    .map(branchId -> UserBranch.builder()
                            .userId(targetUser.getId())
                            .tenantId(tenantId)
                            .branchId(branchId)
                            .build())
                    .toList();
            userBranchRepository.saveAll(userBranches);
        }

        // 6. Map to AccountResponseDTO and return
        return AccountResponseDTO.builder()
                .userId(targetUser.getId())
                .fullName(targetUser.getFullName())
                .email(targetUser.getEmail())
                .phone(targetUser.getPhone())
                .role(role.getValue())
                .isActive(targetUser.isActive())
                .branchIds(distinctBranchIds)
                .build();
    }

    public List<AccountResponseDTO> listAccounts(UUID tenantId) {
        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID must not be null");
        }

        // Fetch user memberships for the tenant
        List<UserTenant> userTenants = userTenantRepository.findAllByTenantId(tenantId);
        if (userTenants.isEmpty()) {
            return List.of();
        }

        // Collect user IDs
        List<UUID> userIds = userTenants.stream()
                .map(UserTenant::getUserId)
                .toList();

        // Fetch all user records
        List<User> users = userRepository.findAllById(userIds);
        Map<UUID, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // Fetch all branch assignments for these users
        List<UserBranch> userBranches = userBranchRepository.findAllByTenantId(tenantId);
        Map<UUID, List<UUID>> userBranchMap = userBranches.stream()
                .collect(Collectors.groupingBy(
                        UserBranch::getUserId,
                        Collectors.mapping(UserBranch::getBranchId, Collectors.toList())
                ));

        // Map to DTOs
        List<AccountResponseDTO> dtos = new ArrayList<>();
        for (UserTenant ut : userTenants) {
            User user = userMap.get(ut.getUserId());
            if (user != null) {
                List<UUID> branchIds = userBranchMap.getOrDefault(user.getId(), List.of());
                dtos.add(AccountResponseDTO.builder()
                        .userId(user.getId())
                        .fullName(user.getFullName())
                        .email(user.getEmail())
                        .phone(user.getPhone())
                        .role(ut.getRole().getValue())
                        .isActive(user.isActive())
                        .branchIds(branchIds)
                        .build());
            }
        }

        return dtos;
    }

    @Transactional
    public void swapRoleAndBranches(UUID tenantId, UUID targetUserId, RoleSwapRequestDTO request) {
        if (tenantId == null || targetUserId == null || request == null) {
            throw new IllegalArgumentException("Parameters must not be null");
        }

        // 1. Fetch the user's relationship with the tenant
        UserTenant userTenant = userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId))
                .orElseThrow(() -> new ResourceNotFoundException("User not found in the current tenant"));

        // 2. Prevent modifying TENANT_ADMIN (role = 1)
        if (userTenant.getRole() == UserRole.TENANT_ADMIN) {
            throw new InvalidOperationException("Cannot modify role or branch assignment of a Tenant Administrator");
        }

        // 3. Convert and validate the new role
        UserRole newRole = UserRole.fromValue(request.getRole());
        if (newRole == UserRole.TENANT_ADMIN) {
            throw new InvalidOperationException("Cannot promote employee to Tenant Administrator role");
        }

        List<UUID> branchIds = request.getBranchIds();
        List<UUID> distinctBranchIds = branchIds == null ? List.of() : branchIds.stream().distinct().toList();

        if (newRole == UserRole.STAFF) {
            if (distinctBranchIds.isEmpty()) {
                throw new BadRequestException("Staff account must be assigned to at least one branch");
            }
        } else if (newRole == UserRole.SALE) {
            if (!distinctBranchIds.isEmpty()) {
                throw new BadRequestException("Sale account must not be assigned to any branch");
            }
        }

        // 4. Validate branch ownership (must all belong to this tenant)
        if (!distinctBranchIds.isEmpty()) {
            List<Branch> tenantBranches = branchRepository.findAllByTenantId(tenantId);
            Set<UUID> tenantBranchIds = tenantBranches.stream()
                    .map(Branch::getId)
                    .collect(Collectors.toSet());

            if (!tenantBranchIds.containsAll(distinctBranchIds)) {
                throw new TenantAccessDeniedException("One or more branches do not belong to this tenant");
            }
        }

        // 5. Update user tenant role
        userTenant.setRole(newRole);
        userTenantRepository.save(userTenant);

        // 6. Update user branch mappings (delete all and save new)
        userBranchRepository.deleteAllByUserIdAndTenantId(targetUserId, tenantId);

        if (!distinctBranchIds.isEmpty()) {
            List<UserBranch> newBranches = distinctBranchIds.stream()
                    .map(branchId -> UserBranch.builder()
                            .userId(targetUserId)
                            .tenantId(tenantId)
                            .branchId(branchId)
                            .build())
                    .toList();
            userBranchRepository.saveAll(newBranches);
        }
    }

    @Transactional
    public void toggleAccountStatus(UUID tenantId, UUID targetUserId, com.carrental.auth.dto.LockAccountRequestDTO request) {
        if (tenantId == null || targetUserId == null || request == null) {
            throw new IllegalArgumentException("Parameters must not be null");
        }

        // 1. Fetch the target user tenant mapping to verify they belong to this tenant
        userTenantRepository.findById(new UserTenant.UserTenantId(targetUserId, tenantId))
                .orElseThrow(() -> new ResourceNotFoundException("User not found in the current tenant"));

        // 2. Fetch current authenticated user to prevent self-locking
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String currentEmail = auth.getName();
            User currentUser = userRepository.findByEmail(currentEmail).orElse(null);
            if (currentUser != null && currentUser.getId().equals(targetUserId)) {
                throw new InvalidOperationException("Cannot lock your own account");
            }
        }

        // 3. Update active status on the User entity
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        targetUser.setActive(request.getIsActive());
        userRepository.save(targetUser);
    }
}
