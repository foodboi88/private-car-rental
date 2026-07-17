package com.carrental.auth.service;

import com.carrental.auth.dto.*;
import com.carrental.auth.entity.*;
import com.carrental.auth.repository.*;
import com.carrental.branch.entity.UserBranch;
import com.carrental.branch.repository.UserBranchRepository;
import com.carrental.common.exception.ResourceNotFoundException;
import com.carrental.common.exception.TenantAccessDeniedException;
import com.carrental.security.JwtTokenProvider;
import com.carrental.security.PasswordService;
import com.carrental.security.TokenService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final UserTenantRepository userTenantRepository;
    private final UserBranchRepository userBranchRepository;
    private final PasswordService passwordService;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository,
                       TenantRepository tenantRepository,
                       UserTenantRepository userTenantRepository,
                       UserBranchRepository userBranchRepository,
                       PasswordService passwordService,
                       JwtTokenProvider jwtTokenProvider,
                       TokenService tokenService) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.userTenantRepository = userTenantRepository;
        this.userBranchRepository = userBranchRepository;
        this.passwordService = passwordService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.tokenService = tokenService;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordService.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!user.isActive()) {
            throw new DisabledException("Account is disabled");
        }

        LoginResponse.UserDto userDto = LoginResponse.UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .isSuperAdmin(user.isSuperAdmin())
                .build();

        // 1. Super Admin Bypass
        if (user.isSuperAdmin()) {
            String accessToken = jwtTokenProvider.generateAccessToken(user, null, "SUPER_ADMIN", List.of());
            String refreshToken = jwtTokenProvider.generateRefreshToken(user);
            tokenService.saveRefreshToken(user.getId(), refreshToken);
            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .requiresTenantSelection(false)
                    .user(userDto)
                    .refreshToken(refreshToken)
                    .build();
        }

        // 2. Fetch tenant memberships
        List<UserTenant> userTenants = userTenantRepository.findAllByUserId(user.getId());
        if (userTenants.isEmpty()) {
            throw new TenantAccessDeniedException("User is not associated with any tenant");
        }

        // 3. Single Tenant Autologin
        if (userTenants.size() == 1) {
            UserTenant ut = userTenants.get(0);
            Tenant tenant = tenantRepository.findById(ut.getTenantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

            if (!tenant.isActive()) {
                throw new TenantAccessDeniedException("Tenant organization is suspended");
            }

            List<UserBranch> userBranches = userBranchRepository.findAllByUserIdAndTenantId(user.getId(), tenant.getId());
            List<UUID> branchIds = userBranches.stream().map(UserBranch::getBranchId).toList();

            String accessToken = jwtTokenProvider.generateAccessToken(user, tenant.getId(), ut.getRole().name(), branchIds);
            String refreshToken = jwtTokenProvider.generateRefreshToken(user);
            tokenService.saveRefreshToken(user.getId(), refreshToken);

            return LoginResponse.builder()
                    .accessToken(accessToken)
                    .requiresTenantSelection(false)
                    .user(userDto)
                    .selectedTenant(LoginResponse.TenantDto.builder()
                            .id(tenant.getId())
                            .name(tenant.getName())
                            .role(ut.getRole().name())
                            .build())
                    .refreshToken(refreshToken)
                    .build();
        }

        // 4. Multi-Tenant Selection Required
        List<TenantOption> tenantOptions = new ArrayList<>();
        for (UserTenant ut : userTenants) {
            Tenant tenant = tenantRepository.findById(ut.getTenantId()).orElse(null);
            if (tenant != null && tenant.isActive()) {
                tenantOptions.add(TenantOption.builder()
                        .tenantId(tenant.getId())
                        .tenantName(tenant.getName())
                        .role(ut.getRole().name())
                        .build());
            }
        }

        if (tenantOptions.isEmpty()) {
            throw new TenantAccessDeniedException("No active tenant associations found");
        }

        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        tokenService.saveRefreshToken(user.getId(), refreshToken);

        return LoginResponse.builder()
                .requiresTenantSelection(true)
                .tenants(tenantOptions)
                .user(userDto)
                .refreshToken(refreshToken)
                .build();
    }

    public LoginResponse selectTenant(SelectTenantRequest request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.isActive()) {
            throw new DisabledException("Account is disabled");
        }

        UserTenant ut = userTenantRepository.findById(new UserTenant.UserTenantId(userId, request.getTenantId()))
                .orElseThrow(() -> new TenantAccessDeniedException("User does not have access to this tenant"));

        Tenant tenant = tenantRepository.findById(request.getTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        if (!tenant.isActive()) {
            throw new TenantAccessDeniedException("Tenant organization is suspended");
        }

        List<UserBranch> userBranches = userBranchRepository.findAllByUserIdAndTenantId(userId, tenant.getId());
        List<UUID> branchIds = userBranches.stream().map(UserBranch::getBranchId).toList();

        String accessToken = jwtTokenProvider.generateAccessToken(user, tenant.getId(), ut.getRole().name(), branchIds);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);
        tokenService.saveRefreshToken(user.getId(), refreshToken);

        LoginResponse.UserDto userDto = LoginResponse.UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .isSuperAdmin(user.isSuperAdmin())
                .build();

        return LoginResponse.builder()
                .accessToken(accessToken)
                .requiresTenantSelection(false)
                .user(userDto)
                .selectedTenant(LoginResponse.TenantDto.builder()
                        .id(tenant.getId())
                        .name(tenant.getName())
                        .role(ut.getRole().name())
                        .build())
                .refreshToken(refreshToken)
                .build();
    }
}
