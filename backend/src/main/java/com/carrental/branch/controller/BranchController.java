package com.carrental.branch.controller;

import com.carrental.branch.dto.*;
import com.carrental.branch.service.BranchService;
import com.carrental.common.dto.ApiResponse;
import com.carrental.common.exception.BadRequestException;
import com.carrental.tenant.TenantContext;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/branches")
public class BranchController {

    private static final Logger logger = LoggerFactory.getLogger(BranchController.class);

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'STAFF', 'SALE')")
    public ResponseEntity<ApiResponse<Page<BranchResponseDTO>>> getBranches(
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) String status,
            Pageable pageable) {

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            logger.debug("Exiting early: Tenant context is required");
            throw new BadRequestException("Tenant context is required");
        }

        Page<BranchResponseDTO> branches = branchService.getBranches(tenantId, search, status, pageable);
        return ResponseEntity.ok(ApiResponse.success(branches, "Branches retrieved successfully"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'STAFF', 'SALE')")
    public ResponseEntity<ApiResponse<BranchResponseDTO>> getBranchById(@PathVariable("id") UUID branchId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            logger.debug("Exiting early: Tenant context is required");
            throw new BadRequestException("Tenant context is required");
        }

        BranchResponseDTO branch = branchService.getBranchById(tenantId, branchId);
        return ResponseEntity.ok(ApiResponse.success(branch, "Branch details retrieved successfully"));
    }

    @PostMapping
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<BranchResponseDTO>> createBranch(@Valid @RequestBody CreateBranchRequestDTO request) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            logger.debug("Exiting early: Tenant context is required");
            throw new BadRequestException("Tenant context is required");
        }

        BranchResponseDTO branch = branchService.createBranch(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(branch, "Branch created successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<BranchResponseDTO>> updateBranch(
            @PathVariable("id") UUID branchId,
            @Valid @RequestBody UpdateBranchRequestDTO request) {

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            logger.debug("Exiting early: Tenant context is required");
            throw new BadRequestException("Tenant context is required");
        }

        BranchResponseDTO branch = branchService.updateBranch(tenantId, branchId, request);
        return ResponseEntity.ok(ApiResponse.success(branch, "Branch updated successfully"));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<BranchResponseDTO>> changeBranchStatus(
            @PathVariable("id") UUID branchId,
            @Valid @RequestBody BranchStatusRequestDTO request) {

        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            logger.debug("Exiting early: Tenant context is required");
            throw new BadRequestException("Tenant context is required");
        }

        BranchResponseDTO branch = branchService.changeBranchStatus(tenantId, branchId, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success(branch, "Branch status updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteBranch(@PathVariable("id") UUID branchId) {
        UUID tenantId = TenantContext.getTenantId();
        if (tenantId == null) {
            logger.debug("Exiting early: Tenant context is required");
            throw new BadRequestException("Tenant context is required");
        }

        branchService.deleteBranch(tenantId, branchId);
        return ResponseEntity.ok(ApiResponse.success(null, "Branch deleted successfully"));
    }
}
