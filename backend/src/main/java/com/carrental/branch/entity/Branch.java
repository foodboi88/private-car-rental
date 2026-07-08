package com.carrental.branch.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "branches")
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(nullable = false)
    private String name;

    private String address;
    private String phone;
    private String email;

    @Column(name = "is_central")
    private boolean isCentral = false;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    public Branch() {}

    public Branch(UUID id, UUID tenantId, String name, String address, String phone, String email, boolean isCentral, boolean isActive) {
        this.id = id;
        this.tenantId = tenantId;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.isCentral = isCentral;
        this.isActive = isActive;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isCentral() { return isCentral; }
    public void setCentral(boolean central) { isCentral = central; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }

    public static BranchBuilder builder() {
        return new BranchBuilder();
    }

    public static class BranchBuilder {
        private UUID id;
        private UUID tenantId;
        private String name;
        private String address;
        private String phone;
        private String email;
        private boolean isCentral = false;
        private boolean isActive = true;

        public BranchBuilder id(UUID id) { this.id = id; return this; }
        public BranchBuilder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public BranchBuilder name(String name) { this.name = name; return this; }
        public BranchBuilder address(String address) { this.address = address; return this; }
        public BranchBuilder phone(String phone) { this.phone = phone; return this; }
        public BranchBuilder email(String email) { this.email = email; return this; }
        public BranchBuilder isCentral(boolean isCentral) { this.isCentral = isCentral; return this; }
        public BranchBuilder isActive(boolean isActive) { this.isActive = isActive; return this; }

        public Branch build() {
            return new Branch(id, tenantId, name, address, phone, email, isCentral, isActive);
        }
    }
}
