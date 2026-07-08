package com.carrental.tenant;

import java.util.List;
import java.util.UUID;

public class TenantContext {
    private static final ThreadLocal<UUID> CURRENT_TENANT = new ThreadLocal<>();
    private static final ThreadLocal<List<UUID>> CURRENT_BRANCHES = new ThreadLocal<>();

    public static void setTenantId(UUID tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static UUID getTenantId() {
        return CURRENT_TENANT.get();
    }

    public static void setBranchIds(List<UUID> branchIds) {
        CURRENT_BRANCHES.set(branchIds);
    }

    public static List<UUID> getBranchIds() {
        return CURRENT_BRANCHES.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
        CURRENT_BRANCHES.remove();
    }
}
