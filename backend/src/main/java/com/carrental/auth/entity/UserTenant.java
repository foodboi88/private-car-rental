package com.carrental.auth.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "user_tenants")
@IdClass(UserTenant.UserTenantId.class)
public class UserTenant {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Id
    @Column(name = "tenant_id")
    private UUID tenantId;

    @Column(nullable = false)
    private String role;

    @Column(name = "joined_at", insertable = false, updatable = false)
    private OffsetDateTime joinedAt;

    public UserTenant() {}

    public UserTenant(UUID userId, UUID tenantId, String role) {
        this.userId = userId;
        this.tenantId = tenantId;
        this.role = role;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public OffsetDateTime getJoinedAt() { return joinedAt; }

    public static UserTenantBuilder builder() {
        return new UserTenantBuilder();
    }

    public static class UserTenantBuilder {
        private UUID userId;
        private UUID tenantId;
        private String role;

        public UserTenantBuilder userId(UUID userId) { this.userId = userId; return this; }
        public UserTenantBuilder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public UserTenantBuilder role(String role) { this.role = role; return this; }

        public UserTenant build() {
            return new UserTenant(userId, tenantId, role);
        }
    }

    public static class UserTenantId implements Serializable {
        private UUID userId;
        private UUID tenantId;

        public UserTenantId() {}

        public UserTenantId(UUID userId, UUID tenantId) {
            this.userId = userId;
            this.tenantId = tenantId;
        }

        public UUID getUserId() { return userId; }
        public void setUserId(UUID userId) { this.userId = userId; }

        public UUID getTenantId() { return tenantId; }
        public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            UserTenantId that = (UserTenantId) o;
            return Objects.equals(userId, that.userId) && Objects.equals(tenantId, that.tenantId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(userId, tenantId);
        }
    }
}
