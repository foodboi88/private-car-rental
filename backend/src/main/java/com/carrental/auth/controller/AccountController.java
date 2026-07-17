package com.carrental.auth.controller;

import com.carrental.auth.dto.AccountResponseDTO;
import com.carrental.auth.service.AccountManagementService;
import com.carrental.common.dto.ApiResponse;
import com.carrental.common.exception.BadRequestException;
import com.carrental.tenant.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
