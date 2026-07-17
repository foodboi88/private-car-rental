package com.carrental.auth.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

public class RoleSwapRequestDTO {
    @NotNull(message = "Role must not be null")
    @Min(value = 2, message = "Role must be 2 (STAFF) or 3 (SALE)")
    @Max(value = 3, message = "Role must be 2 (STAFF) or 3 (SALE)")
    private Integer role;

    @NotNull(message = "Branch list must not be null")
    private List<UUID> branchIds;

    public RoleSwapRequestDTO() {}

    public RoleSwapRequestDTO(Integer role, List<UUID> branchIds) {
        this.role = role;
        this.branchIds = branchIds;
    }

    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }

    public List<UUID> getBranchIds() { return branchIds; }
    public void setBranchIds(List<UUID> branchIds) { this.branchIds = branchIds; }
}
