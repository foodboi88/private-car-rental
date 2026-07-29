package com.carrental.unit.service;

import com.carrental.auth.entity.Tenant;
import com.carrental.auth.repository.TenantRepository;
import com.carrental.branch.dto.BranchResponseDTO;
import com.carrental.branch.dto.CreateBranchRequestDTO;
import com.carrental.branch.dto.UpdateBranchRequestDTO;
import com.carrental.branch.entity.Branch;
import com.carrental.branch.entity.BranchStatus;
import com.carrental.branch.repository.BranchRepository;
import com.carrental.branch.service.impl.BranchServiceImpl;
import com.carrental.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchServiceTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private TenantRepository tenantRepository;

    @InjectMocks
    private BranchServiceImpl branchService;

    private UUID tenantId;
    private UUID branchId;
    private Tenant tenantStarter;
    private Branch branch;

    @BeforeEach
    void setUp() {
        tenantId = UUID.randomUUID();
        branchId = UUID.randomUUID();

        tenantStarter = Tenant.builder()
                .id(tenantId)
                .name("Test Tenant")
                .domain("test.com")
                .planTier(com.carrental.auth.entity.PlanTier.FREE)
                .isActive(true)
                .build();

        branch = Branch.builder()
                .id(branchId)
                .tenantId(tenantId)
                .code("CN01")
                .name("Chi nhánh Q1")
                .address("123 Nguyễn Huệ")
                .city("TP. HCM")
                .phone("0901234567")
                .status(com.carrental.branch.entity.BranchStatus.ACTIVE)
                .isDeleted(false)
                .build();
    }

    @Test
    @DisplayName("createBranch - Thêm mới chi nhánh thành công khi chưa đạt quota")
    void createBranch_shouldSuccess_whenWithinQuotaAndUniqueCode() {
        CreateBranchRequestDTO request = new CreateBranchRequestDTO("CN02", "Chi nhánh Q7", "0909876543", "456 Nguyễn Hữu Thọ", "TP. HCM", "Quận 7", "Tân Phong", "08:00 - 20:00");

        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenantStarter));
        when(branchRepository.countByTenantIdAndIsDeletedFalse(tenantId)).thenReturn(0L);
        when(branchRepository.existsByTenantIdAndCodeAndIsDeletedFalse(tenantId, "CN02")).thenReturn(false);
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BranchResponseDTO response = branchService.createBranch(tenantId, request);

        assertNotNull(response);
        assertEquals("CN02", response.getCode());
        assertEquals("Chi nhánh Q7", response.getName());
        verify(branchRepository, times(1)).save(any(Branch.class));
    }

    @Test
    @DisplayName("createBranch - Ném ngoại lệ khi đạt mốc Quota tối đa của gói cước")
    void createBranch_shouldThrowQuotaExceeded_whenExceedsMaxBranches() {
        CreateBranchRequestDTO request = new CreateBranchRequestDTO("CN02", "Chi nhánh Q7", "0909876543", "456 Nguyễn Hữu Thọ", "TP. HCM", "Quận 7", "Tân Phong", "08:00 - 20:00");

        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenantStarter));
        when(branchRepository.countByTenantIdAndIsDeletedFalse(tenantId)).thenReturn(1L); // Gói STARTER max 1 branch

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                branchService.createBranch(tenantId, request)
        );

        assertTrue(exception.getMessage().contains("BRANCH_QUOTA_EXCEEDED"));
        verify(branchRepository, never()).save(any(Branch.class));
    }

    @Test
    @DisplayName("createBranch - Ném ngoại lệ khi trùng mã chi nhánh trong Tenant")
    void createBranch_shouldThrowCodeExists_whenCodeAlreadyExists() {
        CreateBranchRequestDTO request = new CreateBranchRequestDTO("CN01", "Chi nhánh trùng mã", "0901234567", "123 Đường A", "TP. HCM", null, null, null);

        when(tenantRepository.findById(tenantId)).thenReturn(Optional.of(tenantStarter));
        when(branchRepository.countByTenantIdAndIsDeletedFalse(tenantId)).thenReturn(0L);
        when(branchRepository.existsByTenantIdAndCodeAndIsDeletedFalse(tenantId, "CN01")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                branchService.createBranch(tenantId, request)
        );

        assertTrue(exception.getMessage().contains("BRANCH_CODE_EXISTS"));
        verify(branchRepository, never()).save(any(Branch.class));
    }

    @Test
    @DisplayName("getBranchById - Tìm thấy chi nhánh theo ID và TenantID")
    void getBranchById_shouldSuccess_whenBranchExists() {
        when(branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)).thenReturn(Optional.of(branch));

        BranchResponseDTO response = branchService.getBranchById(tenantId, branchId);

        assertNotNull(response);
        assertEquals(branchId, response.getId());
        assertEquals("CN01", response.getCode());
    }

    @Test
    @DisplayName("getBranchById - Thất bại ném ResourceNotFoundException khi không tồn tại")
    void getBranchById_shouldThrowResourceNotFound_whenNotExist() {
        when(branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                branchService.getBranchById(tenantId, branchId)
        );
    }

    @Test
    @DisplayName("updateBranch - Cập nhật thông tin chi nhánh thành công")
    void updateBranch_shouldSuccess() {
        UpdateBranchRequestDTO request = new UpdateBranchRequestDTO("Chi nhánh Q1 Mới", "0909999999", "123 Lê Lợi", "TP. HCM", "Quận 1", "Bến Nghé", "07:00 - 21:00");

        when(branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)).thenReturn(Optional.of(branch));
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BranchResponseDTO response = branchService.updateBranch(tenantId, branchId, request);

        assertNotNull(response);
        assertEquals("Chi nhánh Q1 Mới", response.getName());
        assertEquals("0909999999", response.getPhone());
    }

    @Test
    @DisplayName("changeBranchStatus - Đổi trạng thái sang INACTIVE thành công")
    void changeBranchStatus_shouldSuccess() {
        when(branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)).thenReturn(Optional.of(branch));
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BranchResponseDTO response = branchService.changeBranchStatus(tenantId, branchId, "INACTIVE");

        assertNotNull(response);
        assertEquals("INACTIVE", response.getStatus());
    }

    @Test
    @DisplayName("deleteBranch - Đánh dấu Soft Delete thành công")
    void deleteBranch_shouldSoftDelete_whenBranchExists() {
        when(branchRepository.findByIdAndTenantIdAndIsDeletedFalse(branchId, tenantId)).thenReturn(Optional.of(branch));
        when(branchRepository.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));

        branchService.deleteBranch(tenantId, branchId);

        assertTrue(branch.isDeleted());
        assertEquals(BranchStatus.INACTIVE, branch.getStatus());
        verify(branchRepository, times(1)).save(branch);
    }
}
