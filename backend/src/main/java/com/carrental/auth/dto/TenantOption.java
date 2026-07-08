package com.carrental.auth.dto;

import java.util.UUID;

public class TenantOption {
    private UUID tenantId;
    private String tenantName;
    private String role;

    public TenantOption() {}

    public TenantOption(UUID tenantId, String tenantName, String role) {
        this.tenantId = tenantId;
        this.tenantName = tenantName;
        this.role = role;
    }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

    public String getTenantName() { return tenantName; }
    public void setTenantName(String tenantName) { this.tenantName = tenantName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public static TenantOptionBuilder builder() {
        return new TenantOptionBuilder();
    }

    public static class TenantOptionBuilder {
        private UUID tenantId;
        private String tenantName;
        private String role;

        public TenantOptionBuilder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public TenantOptionBuilder tenantName(String tenantName) { this.tenantName = tenantName; return this; }
        public TenantOptionBuilder role(String role) { this.role = role; return this; }

        public TenantOption build() {
            return new TenantOption(tenantId, tenantName, role);
        }
    }
}
