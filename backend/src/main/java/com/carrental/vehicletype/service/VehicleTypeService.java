package com.carrental.vehicletype.service;

import com.carrental.vehicletype.dto.CreateVehicleTypeRequestDTO;
import com.carrental.vehicletype.dto.UpdateVehicleTypeRequestDTO;
import com.carrental.vehicletype.dto.VehicleTypeResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface VehicleTypeService {
  VehicleTypeResponseDTO getVehicleTypeById(UUID tenantId, UUID id);

  VehicleTypeResponseDTO createVehicleType(UUID tenantId, CreateVehicleTypeRequestDTO request);

  VehicleTypeResponseDTO updateVehicleType(UUID tenantId, UUID id, UpdateVehicleTypeRequestDTO request);

  VehicleTypeResponseDTO changeVehicleTypeStatus(UUID tenantId, UUID id, Boolean status);

  void deleteVehicleType(UUID tenantId, UUID id);

  Page<VehicleTypeResponseDTO> getVehicleTypes(UUID tenantId, String search, Boolean isActive, Pageable pageable);
}
