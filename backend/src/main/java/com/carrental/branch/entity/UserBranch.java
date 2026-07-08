package com.carrental.branch.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "user_branches")
@IdClass(UserBranch.UserBranchId.class)
public class UserBranch {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Id
    @Column(name = "branch_id")
    private UUID branchId;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "assigned_at", insertable = false, updatable = false)
    private OffsetDateTime assignedAt;

    public UserBranch() {}

    public UserBranch(UUID userId, UUID branchId, UUID tenantId) {
        this.userId = userId;
        this.branchId = branchId;
        this.tenantId = tenantId;
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public UUID getBranchId() { return branchId; }
    public void setBranchId(UUID branchId) { this.branchId = branchId; }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

    public OffsetDateTime getAssignedAt() { return assignedAt; }

    public static UserBranchBuilder builder() {
        return new UserBranchBuilder();
    }

    public static class UserBranchBuilder {
        private UUID userId;
        private UUID branchId;
        private UUID tenantId;

        public UserBranchBuilder userId(UUID userId) { this.userId = userId; return this; }
        public UserBranchBuilder branchId(UUID branchId) { this.branchId = branchId; return this; }
        public UserBranchBuilder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }

        public UserBranch build() {
            return new UserBranch(userId, branchId, tenantId);
        }
    }

    public static class UserBranchId implements Serializable {
        private UUID userId;
        private UUID branchId;

        public UserBranchId() {}

        public UserBranchId(UUID userId, UUID branchId) {
            this.userId = userId;
            this.branchId = branchId;
        }

        public UUID getUserId() { return userId; }
        public void setUserId(UUID userId) { this.userId = userId; }

        public UUID getBranchId() { return branchId; }
        public void setBranchId(UUID branchId) { this.branchId = branchId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            UserBranchId that = (UserBranchId) o;
            return Objects.equals(userId, that.userId) && Objects.equals(branchId, that.branchId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(userId, branchId);
        }
    }
}
