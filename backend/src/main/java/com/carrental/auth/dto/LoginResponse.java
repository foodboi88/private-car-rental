package com.carrental.auth.dto;

import java.util.List;
import java.util.UUID;

public class LoginResponse {

    private String accessToken;
    private boolean requiresTenantSelection;
    private List<TenantOption> tenants;
    private UserDto user;
    private TenantDto selectedTenant;

    @com.fasterxml.jackson.annotation.JsonIgnore
    private String refreshToken;

    public LoginResponse() {}

    public LoginResponse(String accessToken, boolean requiresTenantSelection, List<TenantOption> tenants, UserDto user, TenantDto selectedTenant) {
        this.accessToken = accessToken;
        this.requiresTenantSelection = requiresTenantSelection;
        this.tenants = tenants;
        this.user = user;
        this.selectedTenant = selectedTenant;
    }

    public LoginResponse(String accessToken, boolean requiresTenantSelection, List<TenantOption> tenants, UserDto user, TenantDto selectedTenant, String refreshToken) {
        this.accessToken = accessToken;
        this.requiresTenantSelection = requiresTenantSelection;
        this.tenants = tenants;
        this.user = user;
        this.selectedTenant = selectedTenant;
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public boolean isRequiresTenantSelection() { return requiresTenantSelection; }
    public void setRequiresTenantSelection(boolean requiresTenantSelection) { this.requiresTenantSelection = requiresTenantSelection; }

    public List<TenantOption> getTenants() { return tenants; }
    public void setTenants(List<TenantOption> tenants) { this.tenants = tenants; }

    public UserDto getUser() { return user; }
    public void setUser(UserDto user) { this.user = user; }

    public TenantDto getSelectedTenant() { return selectedTenant; }
    public void setSelectedTenant(TenantDto selectedTenant) { this.selectedTenant = selectedTenant; }

    public static LoginResponseBuilder builder() {
        return new LoginResponseBuilder();
    }

    public static class LoginResponseBuilder {
        private String accessToken;
        private boolean requiresTenantSelection;
        private List<TenantOption> tenants;
        private UserDto user;
        private TenantDto selectedTenant;
        private String refreshToken;

        public LoginResponseBuilder accessToken(String accessToken) { this.accessToken = accessToken; return this; }
        public LoginResponseBuilder requiresTenantSelection(boolean requiresTenantSelection) { this.requiresTenantSelection = requiresTenantSelection; return this; }
        public LoginResponseBuilder tenants(List<TenantOption> tenants) { this.tenants = tenants; return this; }
        public LoginResponseBuilder user(UserDto user) { this.user = user; return this; }
        public LoginResponseBuilder selectedTenant(TenantDto selectedTenant) { this.selectedTenant = selectedTenant; return this; }
        public LoginResponseBuilder refreshToken(String refreshToken) { this.refreshToken = refreshToken; return this; }

        public LoginResponse build() {
            return new LoginResponse(accessToken, requiresTenantSelection, tenants, user, selectedTenant, refreshToken);
        }
    }

    public static class UserDto {
        private UUID id;
        private String email;
        private String fullName;
        private boolean isSuperAdmin;

        public UserDto() {}

        public UserDto(UUID id, String email, String fullName, boolean isSuperAdmin) {
            this.id = id;
            this.email = email;
            this.fullName = fullName;
            this.isSuperAdmin = isSuperAdmin;
        }

        public UUID getId() { return id; }
        public void setId(UUID id) { this.id = id; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }

        public boolean isSuperAdmin() { return isSuperAdmin; }
        public void setSuperAdmin(boolean superAdmin) { isSuperAdmin = superAdmin; }

        public static UserDtoBuilder builder() {
            return new UserDtoBuilder();
        }

        public static class UserDtoBuilder {
            private UUID id;
            private String email;
            private String fullName;
            private boolean isSuperAdmin;

            public UserDtoBuilder id(UUID id) { this.id = id; return this; }
            public UserDtoBuilder email(String email) { this.email = email; return this; }
            public UserDtoBuilder fullName(String fullName) { this.fullName = fullName; return this; }
            public UserDtoBuilder isSuperAdmin(boolean isSuperAdmin) { this.isSuperAdmin = isSuperAdmin; return this; }

            public UserDto build() {
                return new UserDto(id, email, fullName, isSuperAdmin);
            }
        }
    }

    public static class TenantDto {
        private UUID id;
        private String name;
        private String role;

        public TenantDto() {}

        public TenantDto(UUID id, String name, String role) {
            this.id = id;
            this.name = name;
            this.role = role;
        }

        public UUID getId() { return id; }
        public void setId(UUID id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public static TenantDtoBuilder builder() {
            return new TenantDtoBuilder();
        }

        public static class TenantDtoBuilder {
            private UUID id;
            private String name;
            private String role;

            public TenantDtoBuilder id(UUID id) { this.id = id; return this; }
            public TenantDtoBuilder name(String name) { this.name = name; return this; }
            public TenantDtoBuilder role(String role) { this.role = role; return this; }

            public TenantDto build() {
                return new TenantDto(id, name, role);
            }
        }
    }
}
