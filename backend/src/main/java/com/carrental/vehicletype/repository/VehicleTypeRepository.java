package com.carrental.vehicletype.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.carrental.vehicletype.entity.VehicleType;

public interface VehicleTypeRepository extends JpaRepository<VehicleType, UUID> {
  Optional<VehicleType> findByTenantIdAndId(UUID tenantId, UUID id);

  boolean existsByTenantIdAndNameIgnoreCase(UUID tenantId, String name);

  boolean existsByTenantIdAndNameIgnoreCaseAndIdNot(UUID tenantId, String name, UUID id);

  @Query("SELECT vehicleType FROM VehicleType vehicleType WHERE vehicleType.tenantId = :tenantId " +
      "AND (:search IS NULL OR LOWER(vehicleType.name) LIKE LOWER (CONCAT('%',:search,'%'))) " +
      "AND (:isActive IS NULL OR vehicleType.isActive = :isActive)")
  Page<VehicleType> findByTenantIdWithFilter(
      @Param("tenantId") UUID tenantId,
      @Param("search") String search,
      @Param("isActive") Boolean isActive,
      Pageable pageable);

  @Query("SELECT COUNT(vehicle) FROM Vehicle vehicle WHERE vehicle.tenantId = :tenantId AND vehicle.vehicleTypeId = :vehicleTypeId")
  long countVehiclesByTenantIdAndVehicleTypeId(@Param("tenantId") UUID tenantId, @Param("vehicleTypeId") UUID vehicleTypeId);

}
