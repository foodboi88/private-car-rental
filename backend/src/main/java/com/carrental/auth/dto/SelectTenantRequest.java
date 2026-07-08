package com.carrental.auth.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class SelectTenantRequest {

    @NotNull(message = "Tenant ID must not be null")
    private UUID tenantId;

    public SelectTenantRequest() {}

    public SelectTenantRequest(UUID tenantId) {
        this.tenantId = tenantId;
    }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }
}
