package com.carrental.vehicletype.service.impl;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carrental.common.exception.BadRequestException;
import com.carrental.common.exception.ConflictException;
import com.carrental.common.exception.ResourceNotFoundException;
import com.carrental.vehicletype.dto.CreateVehicleTypeRequestDTO;
import com.carrental.vehicletype.dto.UpdateVehicleTypeRequestDTO;
import com.carrental.vehicletype.dto.VehicleTypeResponseDTO;
import com.carrental.vehicletype.entity.VehicleType;
import com.carrental.vehicletype.repository.VehicleTypeRepository;
import com.carrental.vehicletype.service.VehicleTypeService;

@Service
public class VehicleTypeServiceImpl implements VehicleTypeService {

  private final VehicleTypeRepository vehicleTypeRepository;

  public VehicleTypeServiceImpl(VehicleTypeRepository vehicleTypeRepository) {
    this.vehicleTypeRepository = vehicleTypeRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public Page<VehicleTypeResponseDTO> getVehicleTypes(UUID tenantId, String search, Boolean isActive, Pageable pageable) {
    Page<VehicleType> page = this.vehicleTypeRepository.findByTenantIdWithFilter(tenantId, search, isActive, pageable);
    return page.map(vehicleType -> this.mapToResponseDTO(tenantId, vehicleType));
  }

  @Override
  @Transactional(readOnly = true)
  public VehicleTypeResponseDTO getVehicleTypeById(UUID tenantId, UUID id) {
    VehicleType vehicleType = this.vehicleTypeRepository
        .findByTenantIdAndId(tenantId, id)
        .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found with id: " + id));
    return this.mapToResponseDTO(tenantId, vehicleType);
  }

  @Override
  @Transactional
  public VehicleTypeResponseDTO createVehicleType(UUID tenantId, CreateVehicleTypeRequestDTO request) {
    String requestedVehicleTypeName = request.getName().trim();
    if(this.vehicleTypeRepository.existsByTenantIdAndNameIgnoreCase(tenantId, requestedVehicleTypeName)){
      throw new ConflictException("Tên loại xe đã tồn tại trong hệ thống: " + requestedVehicleTypeName);
    }

    VehicleType vehicleType = new VehicleType();
    vehicleType.setTenantId(tenantId);
    vehicleType.setName(request.getName());
    vehicleType.setDescription(request.getDescription());
    vehicleType.setBasePrice(request.getBasePrice());
    vehicleType.setIsActive(true);

    this.vehicleTypeRepository.save(vehicleType);
    return this.mapToResponseDTO(tenantId, vehicleType);
  }

  @Override
  @Transactional
  public VehicleTypeResponseDTO updateVehicleType(UUID tenantId, UUID id, UpdateVehicleTypeRequestDTO request) {
    VehicleType vehicleType = this.vehicleTypeRepository.findByTenantIdAndId(tenantId, id)
      .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại xe với id: " + id));

    String requestedVehicleTypeName = request.getName().trim();
    if(this.vehicleTypeRepository.existsByTenantIdAndNameIgnoreCase(tenantId, requestedVehicleTypeName)){
      throw new ConflictException("Tên loại xe đã tồn tại trong hệ thống: " + request.getName());
    }

    vehicleType.setName(request.getName());
    vehicleType.setDescription(request.getDescription());
    vehicleType.setBasePrice(request.getBasePrice());

    VehicleType updatedVehicleType = this.vehicleTypeRepository.save(vehicleType);
    return this.mapToResponseDTO(tenantId, updatedVehicleType);
  }

  @Override
  @Transactional
  public VehicleTypeResponseDTO changeVehicleTypeStatus(UUID tenantId, UUID id, Boolean status) {
    VehicleType vehicleType = this.vehicleTypeRepository.findByTenantIdAndId(tenantId, id)
      .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại xe với id: " + id));

    vehicleType.setIsActive(status);
    VehicleType reponseVehicleType = this.vehicleTypeRepository.save(vehicleType);
    return this.mapToResponseDTO(tenantId, reponseVehicleType);
  }

  @Override
  @Transactional
  public void deleteVehicleType(UUID tenantId, UUID id) {
    VehicleType vehicleType = this.vehicleTypeRepository.findByTenantIdAndId(tenantId, id)
      .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại xe với id: " + id));

    long countVehicleOfVehicleType = this.vehicleTypeRepository.countVehiclesByTenantIdAndVehicleTypeId(tenantId, id);
    if(countVehicleOfVehicleType > 0){
      throw new BadRequestException("Không thể xóa loại xe [" + vehicleType.getName() + "] vì đang có " + countVehicleOfVehicleType + " xe thuộc phân khúc này");
    }

    this.vehicleTypeRepository.delete(vehicleType);
  }

  private VehicleTypeResponseDTO mapToResponseDTO(UUID tenantId, VehicleType vehicleType){
    VehicleTypeResponseDTO responseDTO = new VehicleTypeResponseDTO();
    responseDTO.setId(vehicleType.getId());
    responseDTO.setTenantId(tenantId);
    responseDTO.setName(vehicleType.getName());
    responseDTO.setDescription(vehicleType.getDescription());
    responseDTO.setBasePrice(vehicleType.getBasePrice());
    responseDTO.setIsActive(vehicleType.getIsActive());
    responseDTO.setCreatedAt(vehicleType.getCreatedAt());
    responseDTO.setUpdatedAt(vehicleType.getUpdatedAt());

    long count = vehicleTypeRepository.countVehiclesByTenantIdAndVehicleTypeId(tenantId, vehicleType.getId());
    responseDTO.setVehicleCount(count);
    return responseDTO;
  }
}
