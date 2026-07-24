package com.carrental.vehicletype.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicle_types")
public class VehicleType {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "tenant_id", nullable = false)
  private UUID tenantId;

  @Column(name = "name", nullable = false, length = 50)
  private String name;

  @Column(name = "description", columnDefinition = "TEXT")
  private String description;

  @Column(name = "base_price", nullable = false, precision = 12, scale = 2)
  private BigDecimal basePrice;

  @Column(name = "is_active")
  private Boolean isActive;

  @Column(name = "created_at")
  private Instant createdAt;

  @Column(name = "updated_at")
  private Instant updatedAt;

  public VehicleType() {
  };

  public VehicleType(UUID id, UUID tenantId, String name, String description, BigDecimal basePrice, Boolean isActive) {
    this.id = id;
    this.tenantId = tenantId;
    this.name = name;
    this.description = description;
    this.basePrice = basePrice;
    this.isActive = isActive;
  }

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

  public static VehicleTypeBuilder builder() {
    return new VehicleTypeBuilder();
  }

  public static class VehicleTypeBuilder {
    private UUID id;
    private UUID tenantId;
    private String name;
    private String description;
    private BigDecimal basePrice;
    private Boolean isActive;

    public VehicleTypeBuilder id(UUID id) {
      this.id = id;
      return this;
    }

    public VehicleTypeBuilder tenantId(UUID tenantId) {
      this.tenantId = tenantId;
      return this;
    }

    public VehicleTypeBuilder name(String name) {
      this.name = name;
      return this;
    }

    public VehicleTypeBuilder description(String description) {
      this.description = description;
      return this;
    }

    public VehicleTypeBuilder basePrice(BigDecimal basePrice) {
      this.basePrice = basePrice;
      return this;
    }

    public VehicleTypeBuilder isActive(Boolean isActive) {
      this.isActive = isActive;
      return this;
    }

    public VehicleType build() {
      return new VehicleType(id, tenantId, name, description, basePrice, isActive);
    }
  }
}
