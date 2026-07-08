# Project Structure - Car Rental SaaS

**Cập nhật:** 06/07/2026 — Đồng bộ với kiến trúc Multi-Tenant-Multi-Branch và meeting note 03/07/2026.

## Mục lục
1. [Monorepo Overview](#1-monorepo-overview)
2. [Backend Structure](#2-backend-structure)
3. [Frontend Structure](#3-frontend-structure)
4. [Configuration Files](#4-configuration-files)
5. [Package Naming Convention](#5-package-naming-convention)

---

## 1. Monorepo Overview

```
car-rental-saas/
├── backend/                        # Spring Boot (Java 17+)
│   ├── src/
│   ├── pom.xml
│   ├── Dockerfile
│   └── docker-compose.yml
├── frontend/                       # Angular Workspace (17+)
│   ├── projects/
│   │   ├── saas-admin/             # SaaS Admin Portal (Super Admin)
│   │   └── admin-dashboard/        # Admin Dashboard (BO - Mobile-friendly)
│   ├── shared/                     # Shared code: types, interceptors, guards, UI
│   ├── angular.json
│   └── package.json
├── docs/                           # Tài liệu dự án
│   ├── Project-Info.md
│   ├── Project-Structure.md        # ← file này
│   ├── Multi-Tenant-Multi-Branch.md
│   ├── Architecture-Diagram.md
│   ├── Database-Schema.md
│   ├── API-Specification.md
│   ├── Security-Design.md
│   ├── User-Flows.md
│   ├── Roadmap.md
│   ├── analysis/
│   └── meeting-note/
├── .gitignore
└── README.md
```

---

## 2. Backend Structure

### 2.1 Package Tree

```
backend/src/main/java/com/carrental/
│
├── CarRentalApplication.java          # Spring Boot entry point
│
├── config/                            # Cấu hình toàn ứng dụng
│   ├── SecurityConfig.java            # Spring Security: JWT filter, CORS, route permit
│   ├── WebConfig.java                 # CORS mappings, converters
│   ├── SwaggerConfig.java             # OpenAPI / Swagger configuration
│   ├── FlywayConfig.java              # DB migration config
│   └── JacksonConfig.java             # JSON serialization config
│
├── security/                          # Authentication & Authorization
│   ├── JwtTokenProvider.java          # Tạo + validate JWT (access + refresh)
│   ├── JwtAuthenticationFilter.java   # Filter: extract JWT → set SecurityContext
│   ├── TokenService.java              # Token revocation, refresh logic
│   ├── PasswordService.java           # BCrypt hashing
│   └── SecurityHeadersFilter.java     # CSP, X-Frame-Options, HSTS...
│
├── tenant/                            # Tenant context & isolation
│   ├── TenantContext.java             # ThreadLocal: currentTenantId, currentBranchIds
│   ├── TenantResolver.java            # Xác định tenant từ JWT claims
│   └── TenantAccessAspect.java        # AOP: tự động append tenant filter vào query
│
├── auth/                              # Authentication module
│   ├── controller/
│   │   └── AuthController.java        # POST /auth/login, /select-tenant, /switch-tenant, /refresh
│   ├── service/
│   │   └── AuthService.java           # Login logic, tenant list lookup, JWT issuance
│   ├── repository/
│   │   ├── UserRepository.java
│   │   └── UserTenantRepository.java
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── LoginResponse.java
│   │   ├── SelectTenantRequest.java
│   │   ├── TenantOption.java          # {tenantId, name, role}
│   │   └── RegisterRequest.java
│   └── entity/                        # Shared entities
│       ├── User.java
│       └── UserTenant.java
│
├── branch/                            # Branch management
│   ├── controller/
│   │   └── BranchController.java      # CRUD /branches
│   ├── service/
│   │   └── BranchService.java
│   ├── repository/
│   │   └── BranchRepository.java
│   ├── dto/
│   │   ├── BranchRequest.java
│   │   └── BranchResponse.java
│   └── entity/
│       └── Branch.java
│
├── vehicle/                           # Vehicle management
│   ├── controller/
│   │   └── VehicleController.java     # CRUD /vehicles, PATCH /status
│   ├── service/
│   │   ├── VehicleService.java
│   │   └── VehicleAvailabilityService.java  # Kiểm tra xe available theo ngày
│   ├── repository/
│   │   └── VehicleRepository.java
│   ├── dto/
│   │   ├── VehicleRequest.java
│   │   └── VehicleResponse.java
│   └── entity/
│       ├── Vehicle.java
│       └── VehicleType.java
│
├── customer/                          # Customer management
│   ├── controller/
│   │   └── CustomerController.java    # CRUD /customers
│   ├── service/
│   │   └── CustomerService.java
│   ├── repository/
│   │   └── CustomerRepository.java
│   ├── dto/
│   │   ├── CustomerRequest.java
│   │   └── CustomerResponse.java
│   └── entity/
│       └── Customer.java
│
├── booking/                           # Booking & Counter Operations
│   ├── controller/
│   │   └── BookingController.java     # CRUD /bookings, /start, /complete, /cancel
│   ├── service/
│   │   ├── BookingService.java
│   │   ├── BookingPricingService.java # Tính giá booking (days × basePrice × multiplier)
│   │   └── HoldService.java           # Hold Engine: giữ chỗ, release, timeout
│   ├── repository/
│   │   └── BookingRepository.java
│   ├── dto/
│   │   ├── BookingRequest.java
│   │   ├── BookingResponse.java
│   │   ├── StartRentalRequest.java    # Check-out: initial_km, fuel_level
│   │   └── CompleteRentalRequest.java # Check-in: final_km, late_fee, damage_fee
│   └── entity/
│       └── Booking.java
│
├── payment/                           # Payment management
│   ├── controller/
│   │   └── PaymentController.java     # CRUD /payments
│   ├── service/
│   │   ├── PaymentService.java
│   │   └── VietQRService.java         # Sinh mã QR chuyển khoản
│   ├── repository/
│   │   └── PaymentRepository.java
│   ├── dto/
│   │   ├── PaymentRequest.java
│   │   └── PaymentResponse.java
│   └── entity/
│       └── Payment.java
│
├── pricing/                           # Pricing Engine
│   ├── controller/
│   │   └── PricingController.java     # CRUD /pricing-rules, POST /pricing/calculate
│   ├── service/
│   │   └── PricingService.java        # basePrice × dayMultiplier (weekday/weekend)
│   ├── repository/
│   │   └── PricingRuleRepository.java
│   ├── dto/
│   │   ├── PricingRuleRequest.java
│   │   ├── PricingRuleResponse.java
│   │   ├── CalculatePriceRequest.java
│   │   └── CalculatePriceResponse.java
│   └── entity/
│       └── PricingRule.java
│
├── report/                            # Reports & Analytics
│   ├── controller/
│   │   └── ReportController.java      # GET /reports/revenue, /fleet, /customers
│   ├── service/
│   │   ├── RevenueReportService.java
│   │   └── FleetReportService.java
│   └── dto/
│       ├── RevenueReportResponse.java
│       └── FleetReportResponse.java
│
├── common/                            # Shared utilities & cross-cutting concerns
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java    # @ControllerAdvice
│   │   ├── ResourceNotFoundException.java
│   │   ├── TenantAccessDeniedException.java
│   │   └── BookingConflictException.java
│   ├── dto/
│   │   ├── ApiResponse.java           # {success, data, message, timestamp}
│   │   └── PagedResponse.java         # {content, totalElements, totalPages}
│   ├── audit/
│   │   ├── AuditAspect.java           # AOP: log security-relevant operations
│   │   └── AuditEvent.java
│   ├── encryption/
│   │   ├── EncryptionService.java     # AES-256 encrypt/decrypt
│   │   └── AESEncryptionConverter.java # JPA AttributeConverter cho DB column
│   └── validation/
│       └── ValidEnum.java             # Custom validator cho enum fields
│
└── resources/
    ├── application.yml                 # Default config
    ├── application-dev.yml            # Dev overrides
    ├── application-prod.yml           # Production overrides
    └── db/migration/                  # Flyway migrations
        ├── V1__init_schema.sql
        ├── V2__rbac_and_abac.sql
        └── ...
```

### 2.2 Backend Layer Architecture

```
┌─────────────────────────────────────────────┐
│  Controller  ←── DTO validation, @PreAuthorize │
├─────────────────────────────────────────────┤
│  Service     ←── Business logic, transactions  │
├─────────────────────────────────────────────┤
│  Repository  ←── JPA + Specifications         │
├─────────────────────────────────────────────┤
│  Entity      ←── JPA entities, tenant_id     │
└─────────────────────────────────────────────┘

Cross-cutting:
┌─────────────────────────────────────────────┐
│  Security     ←── JWT Filter, TenantContext   │
│  Exception    ←── @ControllerAdvice           │
│  Audit        ←── AOP logging                 │
│  Validation   ←── Bean Validation             │
└─────────────────────────────────────────────┘
```

### 2.3 Test Structure

```
backend/src/test/java/com/carrental/
├── unit/                           # Unit tests
│   ├── service/
│   │   ├── BookingServiceTest.java
│   │   ├── PricingServiceTest.java
│   │   └── AuthServiceTest.java
│   └── security/
│       └── JwtTokenProviderTest.java
├── integration/                    # Integration tests
│   ├── controller/
│   │   ├── AuthControllerIT.java
│   │   ├── BookingControllerIT.java
│   │   └── VehicleControllerIT.java
│   └── TenantIsolationTest.java    # Cross-tenant data leak check
└── resources/
    └── application-test.yml
```

---

## 3. Frontend Structure

### 3.1 Angular Workspace

```
frontend/
├── angular.json                         # Workspace config (2 projects)
├── package.json
├── tsconfig.json
├── projects/
│   ├── saas-admin/                      # SaaS Admin Portal (Port 4200)
│   │   ├── src/
│   │   │   ├── app/
│   │   │   │   ├── core/                # Singleton services, guards
│   │   │   │   │   ├── auth/
│   │   │   │   │   │   ├── auth.service.ts
│   │   │   │   │   │   ├── auth.guard.ts
│   │   │   │   │   │   └── role.guard.ts
│   │   │   │   │   ├── http/
│   │   │   │   │   │   ├── jwt.interceptor.ts
│   │   │   │   │   │   └── error.interceptor.ts
│   │   │   │   │   └── tenant/
│   │   │   │   │       ├── tenant-context.service.ts
│   │   │   │   │       ├── tenant-picker.component.ts  # Màn hình chọn tenant
│   │   │   │   │       └── tenant.resolver.ts
│   │   │   │   ├── shared/             # Shared UI components (admin)
│   │   │   │   │   └── layout/
│   │   │   │   │       ├── header.component.ts
│   │   │   │   │       ├── sidebar.component.ts
│   │   │   │   │       └── footer.component.ts
│   │   │   │   ├── features/           # Feature modules (lazy-loaded)
│   │   │   │   │   ├── tenants/        # Tenant management
│   │   │   │   │   ├── subscriptions/  # Subscription plans
│   │   │   │   │   ├── billing/        # Billing & payments
│   │   │   │   │   └── platform-reports/ # System-wide reports
│   │   │   │   ├── app.config.ts
│   │   │   │   ├── app.routes.ts
│   │   │   │   └── app.component.ts
│   │   │   └── index.html
│   │   └── tsconfig.app.json
│   │
│   └── admin-dashboard/                # Admin Dashboard (Port 4201)
│       ├── src/
│       │   ├── app/
│       │   │   ├── core/               # Auth, HTTP, Tenant (giống trên)
│       │   │   │   ├── auth/
│       │   │   │   │   ├── auth.service.ts
│       │   │   │   │   ├── auth.guard.ts
│       │   │   │   │   └── role.guard.ts
│       │   │   │   ├── http/
│       │   │   │   │   ├── jwt.interceptor.ts
│       │   │   │   │   └── error.interceptor.ts
│       │   │   │   └── tenant/
│       │   │   │       ├── tenant-context.service.ts
│       │   │   │       └── tenant-picker.component.ts
│       │   │   ├── shared/             # Mobile-friendly layout
│       │   │   │   ├── layout/
│       │   │   │   │   ├── header.component.ts
│       │   │   │   │   ├── sidebar.component.ts
│       │   │   │   │   └── bottom-nav.component.ts  # Mobile bottom nav
│       │   │   │   └── ui/             # Responsive primitives
│       │   │   ├── features/           # Lazy-loaded modules
│       │   │   │   ├── dashboard/      # Tổng quan KPIs
│       │   │   │   ├── branches/       # Quản lý chi nhánh
│       │   │   │   ├── vehicles/       # Quản lý xe + Rental Calendar
│       │   │   │   ├── bookings/       # Kanban/Table booking + giao/nhận xe
│       │   │   │   ├── customers/      # Quản lý khách hàng
│       │   │   │   ├── pricing/        # Cấu hình bảng giá
│       │   │   │   ├── reports/        # Báo cáo doanh thu, fleet
│       │   │   │   └── settings/       # Cấu hình tenant, staff
│       │   │   ├── app.config.ts
│       │   │   ├── app.routes.ts
│       │   │   └── app.component.ts
│       │   └── index.html              # Responsive viewport meta
│       └── tsconfig.app.json
│
└── shared/                             # Shared library (cả 2 app cùng dùng)
    ├── types/                          # DTO contracts (đồng bộ với BE OpenAPI)
    │   ├── auth.types.ts
    │   ├── tenant.types.ts
    │   ├── branch.types.ts
    │   ├── vehicle.types.ts
    │   ├── booking.types.ts
    │   ├── customer.types.ts
    │   ├── payment.types.ts
    │   ├── pricing.types.ts
    │   └── common.types.ts             # ApiResponse<T>, PagedResponse<T>
    ├── interceptors/                   # HTTP interceptors (JWT, Error)
    │   ├── jwt.interceptor.ts          # Tự động gắn Authorization header
    │   └── error.interceptor.ts        # Global error handling + redirect
    ├── guards/                         # Route guards
    │   ├── auth.guard.ts               # Kiểm tra đã login chưa
    │   └── role.guard.ts               # Kiểm tra role từ JWT
    ├── services/                       # Shared services
    │   ├── api.service.ts              # Base HTTP service với ApiResponse wrapper
    │   ├── auth.service.ts             # Login, select-tenant, switch-tenant, refresh
    │   └── tenant-context.service.ts   # Current tenant state management
    └── ui/                             # Shared component library (@car-rental/ui)
        ├── button/
        ├── input/
        ├── modal/
        ├── table/
        ├── toast/
        ├── date-picker/
        └── file-upload/
```

### 3.2 Tenant Picker UI Flow (Admin Dashboard)

```
Login Page (/login)
    │
    ▼
Auth Service: POST /auth/login
    │
    ├── requiresTenantSelection = false → redirect /dashboard (TENANT context)
    │
    └── requiresTenantSelection = true  → hiển thị TenantPickerComponent
            │
            │  Hiển thị danh sách Tenant user thuộc về:
            │  ○ RentCar VN (TENANT_ADMIN)
            │  ○ Xe Điện Sài Gòn (STAFF)
            │
            ▼
        User chọn 1 tenant → POST /auth/select-tenant
            │
            ▼
        Nhận JWT (có tenant_id + branch_ids) → redirect /dashboard
            │
            ▼
        Dashboard của tenant đã chọn
            │
            ├── Header hiển thị: [Tên Tenant] ▾
            │   Click → dropdown:
            │     - Switch Tenant → Tenant Picker
            │     - Logout
            │
            └── Branch Switcher (nếu user được gán nhiều branch)
                Branch: [Chi nhánh Quận 1 ▾]
```

---

## 4. Configuration Files

### 4.1 Key Backend Configs

| File | Purpose |
|------|---------|
| `application.yml` | Default: datasource, JWT, server port |
| `application-dev.yml` | Dev overrides: debug logging, local DB |
| `application-prod.yml` | Prod overrides: secrets via env vars |
| `pom.xml` | Maven: dependencies, plugins, profiles |
| `Dockerfile` | Build image: multi-stage (build → runtime) |
| `docker-compose.yml` | Local stack: app + PostgreSQL + MinIO |

### 4.2 Key Frontend Configs

| File | Purpose |
|------|---------|
| `angular.json` | Workspace config: 2 projects, build options |
| `package.json` | Dependencies: Angular, Material, RxJS |
| `tsconfig.json` | TypeScript base config |
| `environment.ts` | API base URL, feature flags (dev) |
| `environment.prod.ts` | Production API URL |

### 4.3 Environment Variables (Backend)

| Variable | Description | Default (dev) |
|----------|-------------|---------------|
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/carrental` |
| `SPRING_DATASOURCE_USERNAME` | DB username | `carrental` |
| `SPRING_DATASOURCE_PASSWORD` | DB password | (secret) |
| `JWT_SECRET` | JWT signing key (min 256 bits) | (secret, dev only) |
| `JWT_EXPIRATION_MS` | Access token TTL | `900000` (15 min) |
| `JWT_REFRESH_EXPIRATION_MS` | Refresh token TTL | `604800000` (7 days) |
| `ENCRYPTION_KEY` | AES-256 encryption key | (secret) |
| `MINIO_ENDPOINT` | MinIO/S3 endpoint | `http://localhost:9000` |
| `MINIO_ACCESS_KEY` | MinIO access key | `minioadmin` |
| `MINIO_SECRET_KEY` | MinIO secret key | (secret) |
| `CORS_ALLOWED_ORIGINS` | Allowed CORS origins | `http://localhost:4200,http://localhost:4201` |

---

## 5. Package Naming Convention

### 5.1 Backend (Java)

```
com.carrental.<module>.<layer>

Ví dụ:
  com.carrental.booking.controller.BookingController
  com.carrental.booking.service.BookingService
  com.carrental.booking.repository.BookingRepository
  com.carrental.booking.dto.BookingRequest
  com.carrental.booking.entity.Booking

Cross-cutting:
  com.carrental.security.JwtTokenProvider
  com.carrental.tenant.TenantContext
  com.carrental.common.exception.GlobalExceptionHandler
```

### 5.2 Backend Naming Rules

| Layer | Suffix | Example |
|-------|--------|---------|
| Controller | `*Controller` | `BookingController` |
| Service | `*Service` | `BookingService` |
| Repository | `*Repository` | `BookingRepository` |
| DTO Request | `*Request` | `BookingRequest` |
| DTO Response | `*Response` | `BookingResponse` |
| Entity | (no suffix) | `Booking` |
| Exception | `*Exception` | `BookingConflictException` |
| Config | `*Config` | `SecurityConfig` |
| Aspect | `*Aspect` | `AuditAspect` |
| Filter | `*Filter` | `JwtAuthenticationFilter` |

### 5.3 Frontend (Angular)

```
Feature modules: kebab-case
  features/bookings/
  features/vehicles/

Services: suffix .service
  auth.service.ts
  booking.service.ts

Guards: suffix .guard
  auth.guard.ts
  role.guard.ts

Interceptors: suffix .interceptor
  jwt.interceptor.ts

Types: suffix .types
  booking.types.ts
  vehicle.types.ts
```
