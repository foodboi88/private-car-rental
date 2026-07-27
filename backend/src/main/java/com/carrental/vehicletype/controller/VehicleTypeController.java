package com.carrental.vehicletype.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.common.dto.ApiResponse;
import com.carrental.common.exception.BadRequestException;
import com.carrental.tenant.TenantContext;
import com.carrental.vehicletype.dto.CreateVehicleTypeRequestDTO;
import com.carrental.vehicletype.dto.UpdateVehicleTypeRequestDTO;
import com.carrental.vehicletype.dto.VehicleTypeResponseDTO;
import com.carrental.vehicletype.dto.VehicleTypeStatusRequestDTO;
import com.carrental.vehicletype.service.VehicleTypeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/vehicle-types")
public class VehicleTypeController {
    private final VehicleTypeService vehicleTypeService;

    public VehicleTypeController(VehicleTypeService vehicleTypeService) {
        this.vehicleTypeService = vehicleTypeService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('TENANT_ADMIN', 'STAFF', 'SALE')")
    public ResponseEntity<ApiResponse<Page<VehicleTypeResponseDTO>>> getVehicleType(
        @RequestParam(name = "search", required = false)
        String search,
        @RequestParam(name = "isActive", required = false)
        Boolean isActive,
        Pageable pageable
    ){
        UUID tenantId = getTenantIdOrThrow();
        Page<VehicleTypeResponseDTO> result = this.vehicleTypeService.getVehicleTypes(tenantId, search, isActive, pageable);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy danh sách loại xe thành công."));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('TENANT_ADMIN','STAFF','SALE')")
    public ResponseEntity<ApiResponse<VehicleTypeResponseDTO>>
    getVehicleTypeById(@PathVariable("id") UUID id){
        UUID tenantId = getTenantIdOrThrow();
        VehicleTypeResponseDTO result = this.vehicleTypeService.getVehicleTypeById(tenantId, id);
        return ResponseEntity.ok(ApiResponse.success(result, "Lấy chi tiết loại xe thành công"));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<VehicleTypeResponseDTO>>
    createVehicleType(
        @Valid @RequestBody CreateVehicleTypeRequestDTO request
    ){
        UUID tenantId = getTenantIdOrThrow();
        VehicleTypeResponseDTO result = this.vehicleTypeService.createVehicleType(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.success(result, "Tạo loại xe thành công"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<VehicleTypeResponseDTO>>
    updateVehicleType(
        @PathVariable("id") UUID id,
        @Valid @RequestBody UpdateVehicleTypeRequestDTO request
    ){
        UUID tenantId = getTenantIdOrThrow();
        VehicleTypeResponseDTO result = this.vehicleTypeService.updateVehicleType(tenantId, id, request);
        return ResponseEntity.ok(ApiResponse.success(result, "Cập nhật loại xe thành công"));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<VehicleTypeResponseDTO>>
    changeVehicleTypeStatus(
        @PathVariable("id") UUID id,
        @Valid @RequestBody VehicleTypeStatusRequestDTO request
    ){
        UUID tenantId = getTenantIdOrThrow();
        VehicleTypeResponseDTO result = this.vehicleTypeService.changeVehicleTypeStatus(tenantId, id, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success(result, "Thay đổi trạng thái loại xe thành công"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<Void>>
    deleteVehicleType(@PathVariable("id") UUID id){
        UUID tenantId = getTenantIdOrThrow();
        this.vehicleTypeService.deleteVehicleType(tenantId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Xóa loại xe thành công"));
    }

    private UUID getTenantIdOrThrow() {
        UUID tenantId = TenantContext.getTenantId();
        if(tenantId == null) {
            throw new BadRequestException("Tenant context is required");
        }
        return tenantId;
    }
}
