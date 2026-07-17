package com.carrental.security;

import java.util.List;
import java.util.UUID;

public class UserPrincipal {
    private final UUID userId;
    private final UUID tenantId;
    private final int role; // 1: TENANT_ADMIN, 2: STAFF, 3: SALE
    private final List<UUID> branchIds;
    private final boolean isSuperAdmin;

    public UserPrincipal(UUID userId, UUID tenantId, int role, List<UUID> branchIds, boolean isSuperAdmin) {
        this.userId = userId;
        this.tenantId = tenantId;
        this.role = role;
        this.branchIds = branchIds;
        this.isSuperAdmin = isSuperAdmin;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public int getRole() {
        return role;
    }

    public List<UUID> getBranchIds() {
        return branchIds;
    }

    public boolean isSuperAdmin() {
        return isSuperAdmin;
    }
}
