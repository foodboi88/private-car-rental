package com.carrental.vehicletype.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateVehicleTypeRequestDTO {
  @NotBlank(message = "Tên loại xe không được để trống")
  @Size(max = 50, message = "Tên loại xe tối đa 50 ký tự")
  private String name;

  private String description;

  @NotNull(message = "Giá cơ bản không được để trống")
  @DecimalMin(value = "0.0", message = "Giá cơ bản phải lớn hơn hoặc bằng 0")
  private BigDecimal basePrice;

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

  public UpdateVehicleTypeRequestDTO() {
  }

  public UpdateVehicleTypeRequestDTO(String name, String description, BigDecimal basePrice) {
    this.name = name;
    this.description = description;
    this.basePrice = basePrice;
  }

  public static class UpdateVehicleTypeRequestDTOBuilder {
    private String name;
    private String description;
    private BigDecimal basePrice;

    public UpdateVehicleTypeRequestDTOBuilder name(String name) {
      this.name = name;
      return this;
    }

    public UpdateVehicleTypeRequestDTOBuilder description(String description) {
      this.description = description;
      return this;
    }

    public UpdateVehicleTypeRequestDTOBuilder basePrice(BigDecimal basePrice) {
      this.basePrice = basePrice;
      return this;
    }

    public UpdateVehicleTypeRequestDTO build() {
      return new UpdateVehicleTypeRequestDTO(name, description, basePrice);
    }
  }

  public UpdateVehicleTypeRequestDTO builder() {
    return new UpdateVehicleTypeRequestDTO();
  }
}
