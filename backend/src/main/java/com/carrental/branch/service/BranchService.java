package com.carrental.branch.service;

import com.carrental.branch.dto.BranchResponseDTO;
import com.carrental.branch.dto.CreateBranchRequestDTO;
import com.carrental.branch.dto.UpdateBranchRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BranchService {

    Page<BranchResponseDTO> getBranches(UUID tenantId, String search, String status, Pageable pageable);

    BranchResponseDTO getBranchById(UUID tenantId, UUID branchId);

    BranchResponseDTO createBranch(UUID tenantId, CreateBranchRequestDTO request);

    BranchResponseDTO updateBranch(UUID tenantId, UUID branchId, UpdateBranchRequestDTO request);

    BranchResponseDTO changeBranchStatus(UUID tenantId, UUID branchId, String newStatus);

    void deleteBranch(UUID tenantId, UUID branchId);
}
