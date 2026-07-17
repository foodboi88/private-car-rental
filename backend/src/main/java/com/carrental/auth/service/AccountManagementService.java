package com.carrental.auth.service;

import com.carrental.auth.dto.AccountResponseDTO;
import com.carrental.auth.entity.User;
import com.carrental.auth.entity.UserTenant;
import com.carrental.auth.repository.UserRepository;
import com.carrental.auth.repository.UserTenantRepository;
import com.carrental.branch.entity.UserBranch;
import com.carrental.branch.repository.UserBranchRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AccountManagementService {

    private final UserRepository userRepository;
    private final UserTenantRepository userTenantRepository;
    private final UserBranchRepository userBranchRepository;

    public AccountManagementService(UserRepository userRepository,
                                    UserTenantRepository userTenantRepository,
                                    UserBranchRepository userBranchRepository) {
        this.userRepository = userRepository;
        this.userTenantRepository = userTenantRepository;
        this.userBranchRepository = userBranchRepository;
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
}
