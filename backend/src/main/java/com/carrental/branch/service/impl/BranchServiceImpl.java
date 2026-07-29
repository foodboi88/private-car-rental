package com.carrental.branch.service.impl;

import com.carrental.auth.entity.PlanTier;
import com.carrental.auth.entity.Tenant;
import com.carrental.auth.repository.TenantRepository;
import com.carrental.branch.dto.BranchResponseDTO;
import com.carrental.branch.dto.CreateBranchRequestDTO;
import com.carrental.branch.dto.UpdateBranchRequestDTO;
import com.carrental.branch.entity.Branch;
import com.carrental.branch.entity.BranchStatus;
import com.carrental.branch.repository.BranchRepository;
import com.carrental.branch.service.BranchService;
import com.carrental.common.exception.ConflictException;
import com.carrental.common.exception.QuotaExceededException;
import com.carrental.common.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class BranchServiceImpl implements BranchService {

    private static final Logger logger = LoggerFactory.getLogger(BranchServiceImpl.class);

    private final BranchRepository branchRepository;
    private final TenantRepository tenantRepository;

    public BranchServiceImpl(BranchRepository branchRepository, TenantRepository tenantRepository) {
        this.branchRepository = branchRepository;
        this.tenantRepository = tenantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BranchResponseDTO> getBranches(UUID tenantId, String search, String status, Pageable pageable) {
        logger.debug("Fetching branches for tenant {} with search '{}' and status '{}'", tenantId, search, status);
        Page<Branch> branchPage = branchRepository.searchBranches(tenantId, search, status, pageable);
        return branchPage.map(this::mapToResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public BranchResponseDTO getBranchById(UUID tenantId, UUID branchId) {
        logger.debug("Fetching branch {} for tenant {}", branchId, tenantId);
        Branch branch = branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)
                .orElseThrow(() -> {
                    logger.debug("Exiting early: Branch {} not found for tenant {}", branchId, tenantId);
                    return new ResourceNotFoundException("Branch not found with id: " + branchId);
                });
        return mapToResponseDTO(branch);
    }

    @Override
    @Transactional
    public BranchResponseDTO createBranch(UUID tenantId, CreateBranchRequestDTO request) {
        logger.debug("Creating new branch with code '{}' for tenant {}", request.getCode(), tenantId);

        // 1. Quota Validation
        long currentBranchCount = branchRepository.countByTenantIdAndIsDeletedFalse(tenantId);
        int maxBranches = resolveMaxBranchesForTenant(tenantId);

        if (currentBranchCount >= maxBranches) {
            logger.debug("Exiting early: Tenant {} reached max branch quota ({} >= {})", tenantId, currentBranchCount, maxBranches);
            throw new QuotaExceededException("BRANCH_QUOTA_EXCEEDED: Maximum branch limit of " + maxBranches + " reached for your package tier");
        }

        // 2. Code Uniqueness Check within Tenant
        if (request.getCode() != null && branchRepository.existsByTenantIdAndCodeAndIsDeletedFalse(tenantId, request.getCode())) {
            logger.debug("Exiting early: Branch code '{}' already exists for tenant {}", request.getCode(), tenantId);
            throw new ConflictException("BRANCH_CODE_EXISTS: Branch code '" + request.getCode() + "' already exists in your organization");
        }

        Branch branch = Branch.builder()
                .tenantId(tenantId)
                .code(request.getCode())
                .name(request.getName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .city(request.getCity())
                .district(request.getDistrict())
                .ward(request.getWard())
                .openingHours(request.getOpeningHours())
                .status(BranchStatus.ACTIVE)
                .isCentral(false)
                .isActive(true)
                .isDeleted(false)
                .build();

        Branch savedBranch = branchRepository.save(branch);
        logger.info("Successfully created branch {} (Code: {}) for tenant {}", savedBranch.getId(), savedBranch.getCode(), tenantId);
        return mapToResponseDTO(savedBranch);
    }

    @Override
    @Transactional
    public BranchResponseDTO updateBranch(UUID tenantId, UUID branchId, UpdateBranchRequestDTO request) {
        logger.debug("Updating branch {} for tenant {}", branchId, tenantId);

        Branch branch = branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)
                .orElseThrow(() -> {
                    logger.debug("Exiting early: Branch {} not found for tenant {}", branchId, tenantId);
                    return new ResourceNotFoundException("Branch not found with id: " + branchId);
                });

        branch.setName(request.getName());
        branch.setPhone(request.getPhone());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setDistrict(request.getDistrict());
        branch.setWard(request.getWard());
        branch.setOpeningHours(request.getOpeningHours());

        Branch updatedBranch = branchRepository.save(branch);
        logger.info("Successfully updated branch {} for tenant {}", branchId, tenantId);
        return mapToResponseDTO(updatedBranch);
    }

    @Override
    @Transactional
    public BranchResponseDTO changeBranchStatus(UUID tenantId, UUID branchId, String newStatus) {
        logger.debug("Changing status of branch {} to '{}' for tenant {}", branchId, newStatus, tenantId);

        Branch branch = branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)
                .orElseThrow(() -> {
                    logger.debug("Exiting early: Branch {} not found for tenant {}", branchId, tenantId);
                    return new ResourceNotFoundException("Branch not found with id: " + branchId);
                });

        BranchStatus statusEnum = BranchStatus.fromString(newStatus);
        branch.setStatus(statusEnum);
        branch.setActive(statusEnum == BranchStatus.ACTIVE);

        Branch updatedBranch = branchRepository.save(branch);
        logger.info("Successfully updated branch {} status to {} for tenant {}", branchId, newStatus, tenantId);
        return mapToResponseDTO(updatedBranch);
    }

    @Override
    @Transactional
    public void deleteBranch(UUID tenantId, UUID branchId) {
        logger.debug("Attempting to delete branch {} for tenant {}", branchId, tenantId);

        Branch branch = branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)
                .orElseThrow(() -> {
                    logger.debug("Exiting early: Branch {} not found for tenant {}", branchId, tenantId);
                    return new ResourceNotFoundException("Branch not found with id: " + branchId);
                });

        // Soft Delete
        branch.setDeleted(true);
        branch.setActive(false);
        branch.setStatus(BranchStatus.INACTIVE);
        branchRepository.save(branch);
        logger.info("Successfully soft-deleted branch {} for tenant {}", branchId, tenantId);
    }

    private int resolveMaxBranchesForTenant(UUID tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId).orElse(null);
        if (tenant == null || tenant.getPlanTier() == null) {
            logger.debug("Tenant {} or planTier null, defaulting to 1 branch limit", tenantId);
            return 1;
        }

        PlanTier tier = tenant.getPlanTier();
        switch (tier) {
            case BASIC:
            case PRO:
                return 3;
            case ENTERPRISE:
                return 10;
            case FREE:
            default:
                return 1;
        }
    }

    private BranchResponseDTO mapToResponseDTO(Branch branch) {
        return BranchResponseDTO.builder()
                .id(branch.getId())
                .tenantId(branch.getTenantId())
                .code(branch.getCode())
                .name(branch.getName())
                .phone(branch.getPhone())
                .address(branch.getAddress())
                .city(branch.getCity())
                .district(branch.getDistrict())
                .ward(branch.getWard())
                .openingHours(branch.getOpeningHours())
                .status(branch.getStatus() != null ? branch.getStatus().name() : "ACTIVE")
                .isCentral(branch.isCentral())
                .vehicleCount(0) // Default 0 for MVP
                .createdAt(branch.getCreatedAt())
                .updatedAt(branch.getUpdatedAt())
                .build();
    }
}
