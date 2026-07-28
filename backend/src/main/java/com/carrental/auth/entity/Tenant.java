package com.carrental.auth.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "tenants")
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String domain;

    @Column(name = "plan_tier", nullable = false)
    private PlanTier planTier = PlanTier.FREE;

    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(columnDefinition = "jsonb")
    private String settings;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    public Tenant() {}

    public Tenant(UUID id, String name, String domain, PlanTier planTier, String logoUrl, String contactEmail, String contactPhone, String settings, boolean isActive) {
        this.id = id;
        this.name = name;
        this.domain = domain;
        this.planTier = planTier != null ? planTier : PlanTier.FREE;
        this.logoUrl = logoUrl;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.settings = settings;
        this.isActive = isActive;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDomain() { return domain; }
    public void setDomain(String domain) { this.domain = domain; }

    public PlanTier getPlanTier() { return planTier; }
    public void setPlanTier(PlanTier planTier) { this.planTier = planTier; }

    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getSettings() { return settings; }
    public void setSettings(String settings) { this.settings = settings; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }

    public static TenantBuilder builder() {
        return new TenantBuilder();
    }

    public static class TenantBuilder {
        private UUID id;
        private String name;
        private String domain;
        private PlanTier planTier = PlanTier.FREE;
        private String logoUrl;
        private String contactEmail;
        private String contactPhone;
        private String settings;
        private boolean isActive = true;

        public TenantBuilder id(UUID id) { this.id = id; return this; }
        public TenantBuilder name(String name) { this.name = name; return this; }
        public TenantBuilder domain(String domain) { this.domain = domain; return this; }
        public TenantBuilder planTier(PlanTier planTier) { this.planTier = planTier; return this; }
        public TenantBuilder logoUrl(String logoUrl) { this.logoUrl = logoUrl; return this; }
        public TenantBuilder contactEmail(String contactEmail) { this.contactEmail = contactEmail; return this; }
        public TenantBuilder contactPhone(String contactPhone) { this.contactPhone = contactPhone; return this; }
        public TenantBuilder settings(String settings) { this.settings = settings; return this; }
        public TenantBuilder isActive(boolean isActive) { this.isActive = isActive; return this; }

        public Tenant build() {
            return new Tenant(id, name, domain, planTier, logoUrl, contactEmail, contactPhone, settings, isActive);
        }
    }
}
