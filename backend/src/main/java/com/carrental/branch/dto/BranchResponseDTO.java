package com.carrental.branch.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public class BranchResponseDTO {

    private UUID id;
    private UUID tenantId;
    private String code;
    private String name;
    private String phone;
    private String address;
    private String city;
    private String district;
    private String ward;
    private String openingHours;
    private String status;
    private boolean isCentral;
    private long vehicleCount;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public BranchResponseDTO() {}

    public BranchResponseDTO(UUID id, UUID tenantId, String code, String name, String phone, String address, String city, String district, String ward, String openingHours, String status, boolean isCentral, long vehicleCount, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id;
        this.tenantId = tenantId;
        this.code = code;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.district = district;
        this.ward = ward;
        this.openingHours = openingHours;
        this.status = status;
        this.isCentral = isCentral;
        this.vehicleCount = vehicleCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getTenantId() { return tenantId; }
    public void setTenantId(UUID tenantId) { this.tenantId = tenantId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getWard() { return ward; }
    public void setWard(String ward) { this.ward = ward; }

    public String getOpeningHours() { return openingHours; }
    public void setOpeningHours(String openingHours) { this.openingHours = openingHours; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isCentral() { return isCentral; }
    public void setCentral(boolean isCentral) { this.isCentral = isCentral; }

    public long getVehicleCount() { return vehicleCount; }
    public void setVehicleCount(long vehicleCount) { this.vehicleCount = vehicleCount; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static BranchResponseDTOBuilder builder() {
        return new BranchResponseDTOBuilder();
    }

    public static class BranchResponseDTOBuilder {
        private UUID id;
        private UUID tenantId;
        private String code;
        private String name;
        private String phone;
        private String address;
        private String city;
        private String district;
        private String ward;
        private String openingHours;
        private String status;
        private boolean isCentral;
        private long vehicleCount;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;

        public BranchResponseDTOBuilder id(UUID id) { this.id = id; return this; }
        public BranchResponseDTOBuilder tenantId(UUID tenantId) { this.tenantId = tenantId; return this; }
        public BranchResponseDTOBuilder code(String code) { this.code = code; return this; }
        public BranchResponseDTOBuilder name(String name) { this.name = name; return this; }
        public BranchResponseDTOBuilder phone(String phone) { this.phone = phone; return this; }
        public BranchResponseDTOBuilder address(String address) { this.address = address; return this; }
        public BranchResponseDTOBuilder city(String city) { this.city = city; return this; }
        public BranchResponseDTOBuilder district(String district) { this.district = district; return this; }
        public BranchResponseDTOBuilder ward(String ward) { this.ward = ward; return this; }
        public BranchResponseDTOBuilder openingHours(String openingHours) { this.openingHours = openingHours; return this; }
        public BranchResponseDTOBuilder status(String status) { this.status = status; return this; }
        public BranchResponseDTOBuilder isCentral(boolean isCentral) { this.isCentral = isCentral; return this; }
        public BranchResponseDTOBuilder vehicleCount(long vehicleCount) { this.vehicleCount = vehicleCount; return this; }
        public BranchResponseDTOBuilder createdAt(OffsetDateTime createdAt) { this.createdAt = createdAt; return this; }
        public BranchResponseDTOBuilder updatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public BranchResponseDTO build() {
            return new BranchResponseDTO(id, tenantId, code, name, phone, address, city, district, ward, openingHours, status, isCentral, vehicleCount, createdAt, updatedAt);
        }
    }
}
