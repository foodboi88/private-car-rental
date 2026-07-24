package com.carrental.vehicletype.dto;

import jakarta.validation.constraints.NotNull;

public class VehicleTypeStatusRequestDTO {
  @NotNull(message = "Trạng thái isActive không được để trống")
  private Boolean status;

  public Boolean getStatus() {
    return status;
  }

  public void setStatus(Boolean status) {
    this.status = status;
  }

  public VehicleTypeStatusRequestDTO() {
  }

  public VehicleTypeStatusRequestDTO(Boolean status) {
    this.status = status;
  }

  public static class VehicleTypeStatusRequestDTOBuilder {
    private Boolean status;

    public VehicleTypeStatusRequestDTOBuilder status(Boolean status) {
      this.status = status;
      return this;
    }

    public VehicleTypeStatusRequestDTO build() {
      return new VehicleTypeStatusRequestDTO(status);
    }
  }

  public VehicleTypeStatusRequestDTO builder() {
    return new VehicleTypeStatusRequestDTO();
  }
}
