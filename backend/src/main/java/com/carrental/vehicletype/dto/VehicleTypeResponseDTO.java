package com.carrental.vehicletype.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class VehicleTypeResponseDTO {
  private UUID id;
  private UUID tenantId;
  private String name;
  private String description;
  private BigDecimal basePrice;
  private Boolean isActive;
  private long vehicleCount;
  private Instant createdAt;
  private Instant updatedAt;

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public UUID getTenantId() {
    return tenantId;
  }

  public void setTenantId(UUID tenantId) {
    this.tenantId = tenantId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public BigDecimal getBasePrice() {
    return basePrice;
  }

  public void setBasePrice(BigDecimal basePrice) {
    this.basePrice = basePrice;
  }

  public Boolean getIsActive() {
    return isActive;
  }

  public void setIsActive(Boolean active) {
    isActive = active;
  }

  public long getVehicleCount() {
    return vehicleCount;
  }

  public void setVehicleCount(long vehicleCount) {
    this.vehicleCount = vehicleCount;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Instant createdAt) {
    this.createdAt = createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Instant updatedAt) {
    this.updatedAt = updatedAt;
  }

  public VehicleTypeResponseDTO() {
  }

  public VehicleTypeResponseDTO(UUID id, UUID tenantId, String name, String description, BigDecimal basePrice,
      Boolean isActive, long vehicleCount, Instant createdAt, Instant updatedAt) {
    this.id = id;
    this.tenantId = tenantId;
    this.name = name;
    this.description = description;
    this.basePrice = basePrice;
    this.isActive = isActive;
    this.vehicleCount = vehicleCount;
    this.createdAt = createdAt;
    this.updatedAt = updatedAt;
  }

  public static class VehicleTypeResponseDTOBuilder {
    private UUID id;
    private UUID tenantId;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private Boolean isActive;
    private long vehicleCount;
    private Instant createdAt;
    private Instant updatedAt;

    public VehicleTypeResponseDTOBuilder id(UUID id) {
      this.id = id;
      return this;
    }

    public VehicleTypeResponseDTOBuilder tenantId(UUID tenantId) {
      this.tenantId = tenantId;
      return this;
    }

    public VehicleTypeResponseDTOBuilder name(String name) {
      this.name = name;
      return this;
    }

    public VehicleTypeResponseDTOBuilder description(String description) {
      this.description = description;
      return this;
    }

    public VehicleTypeResponseDTOBuilder basePrice(BigDecimal basePrice) {
      this.basePrice = basePrice;
      return this;
    }

    public VehicleTypeResponseDTOBuilder isActive(Boolean isActive) {
      this.isActive = isActive;
      return this;
    }

    public VehicleTypeResponseDTOBuilder vehicleCount(long vehicleCount) {
      this.vehicleCount = vehicleCount;
      return this;
    }

    public VehicleTypeResponseDTOBuilder createdAt(Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public VehicleTypeResponseDTOBuilder updatedAt(Instant updatedAt) {
      this.updatedAt = updatedAt;
      return this;
    }

    public VehicleTypeResponseDTO build() {
      return new VehicleTypeResponseDTO(id, tenantId, name, description, basePrice, isActive, vehicleCount, createdAt,
          updatedAt);
    }
  }

  public static VehicleTypeResponseDTOBuilder builder() {
    return new VehicleTypeResponseDTOBuilder();
  }
}
