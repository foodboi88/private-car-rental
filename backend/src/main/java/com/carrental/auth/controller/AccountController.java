package com.carrental.auth.controller;

import com.carrental.auth.dto.AccountResponseDTO;
import com.carrental.auth.dto.CreateAccountRequestDTO;
import com.carrental.auth.service.AccountManagementService;
import com.carrental.common.dto.ApiResponse;
import com.carrental.common.exception.BadRequestException;
import com.carrental.tenant.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class AccountController {

    private final AccountManagementService accountManagementService;

    public AccountController(AccountManagementService accountManagementService) {
        this.accountManagementService = accountManagementService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AccountResponseDTO>>> listAccounts() {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BadRequestException("Tenant context is required");
        }

        List<AccountResponseDTO> accounts = accountManagementService.listAccounts(tenantId);
        return ResponseEntity.ok(ApiResponse.success(accounts, "Accounts retrieved successfully"));
    }

    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<Void>> swapRoleAndBranches(
            @PathVariable("id") UUID targetUserId,
            @jakarta.validation.Valid @RequestBody com.carrental.auth.dto.RoleSwapRequestDTO request) {

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BadRequestException("Tenant context is required");
        }

        accountManagementService.swapRoleAndBranches(tenantId, targetUserId, request);
        return ResponseEntity.ok(ApiResponse.success(null, "Role and branch assignments updated successfully"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> toggleAccountStatus(
            @PathVariable("id") UUID targetUserId,
            @jakarta.validation.Valid @RequestBody com.carrental.auth.dto.LockAccountRequestDTO request) {

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BadRequestException("Tenant context is required");
        }

        accountManagementService.toggleAccountStatus(tenantId, targetUserId, request);
        return ResponseEntity.ok(ApiResponse.success(null, "Account status updated successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AccountResponseDTO>> createAccount(
            @jakarta.validation.Valid @RequestBody CreateAccountRequestDTO request) {

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            throw new BadRequestException("Tenant context is required");
        }

        AccountResponseDTO response = accountManagementService.createAccount(tenantId, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Account created successfully"));
    }
}
