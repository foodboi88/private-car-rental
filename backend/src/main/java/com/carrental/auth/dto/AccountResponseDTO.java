package com.carrental.auth.dto;

import java.util.List;
import java.util.UUID;

public class AccountResponseDTO {
    private UUID userId;
    private String fullName;
    private String email;
    private String phone;
    private Integer role; // 1: TENANT_ADMIN, 2: STAFF, 3: SALE
    private boolean isActive;
    private List<UUID> branchIds;

    public AccountResponseDTO() {}

    public AccountResponseDTO(UUID userId, String fullName, String email, String phone, Integer role, boolean isActive, List<UUID> branchIds) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.isActive = isActive;
        this.branchIds = branchIds;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public List<UUID> getBranchIds() { return branchIds; }
    public void setBranchIds(List<UUID> branchIds) { this.branchIds = branchIds; }

    public static AccountResponseDTOBuilder builder() {
        return new AccountResponseDTOBuilder();
    }

    public static class AccountResponseDTOBuilder {
        private UUID userId;
        private String fullName;
        private String email;
        private String phone;
        private Integer role;
        private boolean isActive;
        private List<UUID> branchIds;

        public AccountResponseDTOBuilder userId(UUID userId) { this.userId = userId; return this; }
        public AccountResponseDTOBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public AccountResponseDTOBuilder email(String email) { this.email = email; return this; }
        public AccountResponseDTOBuilder phone(String phone) { this.phone = phone; return this; }
        public AccountResponseDTOBuilder role(Integer role) { this.role = role; return this; }
        public AccountResponseDTOBuilder isActive(boolean isActive) { this.isActive = isActive; return this; }
        public AccountResponseDTOBuilder branchIds(List<UUID> branchIds) { this.branchIds = branchIds; return this; }

        public AccountResponseDTO build() {
            return new AccountResponseDTO(userId, fullName, email, phone, role, isActive, branchIds);
        }
    }
}
