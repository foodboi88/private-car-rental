package com.carrental.auth.dto;

import jakarta.validation.constraints.NotNull;

public class LockAccountRequestDTO {
    @NotNull(message = "isActive must not be null")
    private Boolean isActive;

    public LockAccountRequestDTO() {}

    public LockAccountRequestDTO(Boolean isActive) {
        this.isActive = isActive;
    }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
