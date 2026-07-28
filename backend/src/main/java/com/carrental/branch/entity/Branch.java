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

    private String code;

    @Column(nullable = false)
    private String name;

    private String address;
    private String city;
    private String district;
    private String ward;
    private String phone;
    private String email;

    @Column(name = "opening_hours")
    private String openingHours;

    @Column(nullable = false)
    private BranchStatus status = BranchStatus.ACTIVE;

    @Column(name = "is_central")
    private boolean isCentral = false;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "is_deleted", nullable = false)
    private boolean isDeleted = false;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    public Branch() {}

    public Branch(UUID id, UUID tenantId, String code, String name, String address, String city, String district, String ward, String phone, String email, String openingHours, BranchStatus status, boolean isCentral, boolean isActive, boolean isDeleted) {
        this.id = id;
        this.tenantId = tenantId;
        this.code = code;
        this.name = name;
        this.address = address;
        this.city = city;
        this.district = district;
        this.ward = ward;
        this.phone = phone;
        this.email = email;
        this.openingHours = openingHours;
        this.status = status != null ? status : BranchStatus.ACTIVE;
        this.isCentral = isCentral;
        this.isActive = isActive;
        this.isDeleted = isDeleted;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }

    public BranchStatus getStatus() { return status; }
    public void setStatus(BranchStatus status) { this.status = status; }

    public boolean isCentral() { return isCentral; }
    public void setCentral(boolean central) { isCentral = central; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }

    public static BranchBuilder builder() {
        return new BranchBuilder();
    }

    public static class BranchBuilder {
        private UUID id;
        private UUID tenantId;
        private String code;
        private String name;
        private String address;
        private String city;
        private String district;
        private String ward;
        private String phone;
        private String email;
        private String openingHours;
        private BranchStatus status = BranchStatus.ACTIVE;
        private boolean isCentral = false;
        private boolean isActive = true;
        private boolean isDeleted = false;

        public BranchBuilder id(UUID id) { this.id = id; return this; }
        public BranchBuilder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public BranchBuilder code(String code) { this.code = code; return this; }
        public BranchBuilder name(String name) { this.name = name; return this; }
        public BranchBuilder address(String address) { this.address = address; return this; }
        public BranchBuilder city(String city) { this.city = city; return this; }
        public BranchBuilder district(String district) { this.district = district; return this; }
        public BranchBuilder ward(String ward) { this.ward = ward; return this; }
        public BranchBuilder phone(String phone) { this.phone = phone; return this; }
        public BranchBuilder email(String email) { this.email = email; return this; }
        public BranchBuilder openingHours(String openingHours) { this.openingHours = openingHours; return this; }
        public BranchBuilder status(BranchStatus status) { this.status = status; return this; }
        public BranchBuilder isCentral(boolean isCentral) { this.isCentral = isCentral; return this; }
        public BranchBuilder isActive(boolean isActive) { this.isActive = isActive; return this; }
        public BranchBuilder isDeleted(boolean isDeleted) { this.isDeleted = isDeleted; return this; }

        public Branch build() {
            return new Branch(id, tenantId, code, name, address, city, district, ward, phone, email, openingHours, status, isCentral, isActive, isDeleted);
        }
    }
}
