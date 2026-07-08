# Architecture Diagram - Car Rental SaaS

## Mục lục
1. [High-Level Architecture](#1-high-level-architecture)
2. [System Context](#2-system-context)
3. [Backend Architecture](#3-backend-architecture)
4. [Frontend Architecture](#4-frontend-architecture)
5. [Database Architecture](#5-database-architecture)
6. [Security Architecture](#6-security-architecture)
7. [Deployment Architecture](#7-deployment-architecture)

---

## 1. High-Level Architecture

```
┌───────────────────────────────────────────────────────────────────────────────────────┐
│                                       CLIENTS                                         │
│  ┌─────────────────┐   ┌─────────────┐            │
│  │   SaaS Admin    │   │   Admin     │            │
│  │  Portal (Super) │   │  Dashboard  │            │
│  │                 │   │(Mobile-friendly)         │
│  └────────┬────────┘   └──────┬──────┘            │
└───────────┼───────────────────┼───────────────────┘
            │                   │
            └─────────┬─────────┘
                      │
                      ▼
┌───────────────────────────────────────────────────────────────────────────────────────┐
│                                   API GATEWAY LAYER                                   │
│  ┌─────────────────────────────────────────────────────────────────────────────────┐  │
│  │                                  Nginx / Gateway                                │  │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌───────────────────┐  │  │
│  │  │   JWT    │  │  Tenant   │  │   Rate   │  │   CORS   │  │  Super Admin       │  │  │
│  │  │   Auth   │  │ Context   │  │  Limit   │  │  Handler │  │  RLS Bypass        │  │  │
│  │  └──────────┘  └──────────┘  └──────────┘  └──────────┘  └───────────────────┘  │  │
│  └─────────────────────────────────────────────────────────────────────────────────┘  │
└───────────────────────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            BACKEND SERVICES                                  │
│                                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │    Auth      │  │   Tenant     │  │   Branch     │  │   Vehicle     │    │
│  │   Service    │  │   Service    │  │   Service    │  │   Service     │    │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘    │
│                                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │  Customer    │  │   Booking    │  │   Payment    │  │   Pricing     │    │
│  │   Service    │  │   Service    │  │   Service    │  │   Service     │    │
│  └──────────────┘  └──────────────┘  └──────────────┘  └──────────────┘    │
│                                                                              │
│  ┌──────────────┐  ┌──────────────┐                                     │
│  │   Report     │  │   Email      │                                     │
│  │   Service    │  │   Service    │  (Transfer, SMS → Phase 2)          │
│  └──────────────┘  └──────────────┘                                     │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                           DATA LAYER                                         │
│                                                                              │
│  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐          │
│  │   PostgreSQL     │  │   Hold Engine    │  │    MinIO/S3      │          │
│  │  (Primary DB)    │  │ (Concurrency)    │  │  (File Storage)  │          │
│  └──────────────────┘  └──────────────────┘  └──────────────────┘          │
│                                                                              │
│  * Redis (Phase 2): dùng cho cache/session khi cần scale                    │
│  * Hold Engine (MVP): giữ chỗ tạm thời, giải quyết concurrent booking       │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. System Context

```
                        ┌─────────────────────────┐
                        │   External Systems      │
                        └─────────────────────────┘
                                    │
        ┌──────────────────────────┼──────────────────────────┐
        │                          │                          │
        ▼                          ▼                          ▼
┌───────────────┐          ┌───────────────┐
│ Email Service │          │ Google Maps   │  (SMS → Phase 2)
│ (SMTP/SendGrid)│         │   API        │
└───────────────┘          └───────────────┘
        │                          │                          │
        └──────────────────────────┼──────────────────────────┘
                                   │
                                   ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                        Car Rental SaaS Platform                              │
│                                                                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐        │
│  │   Tenant A  │  │  Tenant B   │  │  Tenant C   │  │  Tenant N   │        │
│  │  (Công ty   │  │  (Công ty   │  │  (Công ty   │  │  (Công ty   │        │
│  │   thuê xe)  │  │   thuê xe)  │  │   thuê xe)  │  │   thuê xe)  │        │
│  └─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘        │
│        │                │                │                │                │
│        └────────────────┴────────────────┴────────────────┴────────────────┘
│                                   │                                          │
│                                   ▼                                          │
│                    ┌─────────────────────────┐                              │
│                    │  Shared PostgreSQL DB    │                              │
│                    │  (tenant_id isolation)   │                              │
│                    └─────────────────────────┘                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 3. Backend Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           Spring Boot Application                            │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     API Layer (Controllers)                         │    │
│  │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐        │    │
│  │  │  Auth   │ │ Tenant  │ │ Branch  │ │Vehicle  │ │Customer │  ...   │    │
│  │  │Controller│ │Controller│ │Controller│ │Controller│ │Controller│        │    │
│  │  └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘        │    │
│  └───────┼───────────┼───────────┼───────────┼───────────┼──────────────┘    │
│          │           │           │           │           │                   │
│          └───────────┴───────────┴───────────┴───────────┘                   │
│                              │                                               │
│                              ▼                                               │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     Service Layer                                    │    │
│  │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐        │    │
│  │  │  Auth   │ │ Tenant  │ │ Branch  │ │Vehicle  │ │Customer │  ...   │    │
│  │  │ Service │ │ Service │ │ Service │ │ Service │ │ Service │        │    │
│  │  └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘        │    │
│  └───────┼───────────┼───────────┼───────────┼───────────┼──────────────┘    │
│          │           │           │           │           │                   │
│          └───────────┴───────────┴───────────┴───────────┘                   │
│                              │                                               │
│                              ▼                                               │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                   Repository Layer (JPA)                            │    │
│  │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐        │    │
│  │  │  Auth   │ │ Tenant  │ │ Branch  │ │Vehicle  │ │Customer │  ...   │    │
│  │  │Repository│ │Repository│ │Repository│ │Repository│ │Repository│        │    │
│  │  └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘        │    │
│  └───────┼───────────┼───────────┼───────────┼───────────┼──────────────┘    │
│          │           │           │           │           │                   │
│          └───────────┴───────────┴───────────┴───────────┘                   │
│                              │                                               │
│                              ▼                                               │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     Database (PostgreSQL)                            │    │
│  │  ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐        │    │
│  │  │tenants  │ │branches │ │vehicles │ │customers│ │bookings │  ...   │    │
│  │  └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘        │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     Security Layer                                   │    │
│  │  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐      │    │
│  │  │    JWT     │ │   Tenant   │ │    Role     │ │  Method     │      │    │
│  │  │   Filter   │ │  Context   │ │   Security  │ │  Security   │      │    │
│  │  └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘      │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     Exception Handling                                 │    │
│  │  ┌─────────────────────────────────────────────────────────────┐    │    │
│  │  │              GlobalExceptionHandler                          │    │    │
│  │  │  - ResourceNotFoundException                                │    │    │
│  │  │  - TenantAccessDeniedException                              │    │    │
│  │  │  - BookingConflictException                                 │    │    │
│  │  │  - ValidationException                                      │    │    │
│  │  └─────────────────────────────────────────────────────────────┘    │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 4. Frontend Architecture

Hệ thống gồm **2 frontend apps** dùng chung stack Angular:

| App | Stack | Port (dev) | Người dùng |
|-----|-------|------------|------------|
| SaaS Admin Portal | Angular 17+ | 4200 | Super Admin |
| Admin Dashboard | Angular 17+ | 4201 | Tenant staff (BO — Branch Manager, Staff) |

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                       FRONTEND LAYER (2 apps)                                │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐  │
│  │                    Admin Frontends (Angular 17+)                      │  │
│  │                                                                      │  │
│  │  ┌────────────────────────────────┐  ┌────────────────────────────┐  │  │
│  │  │  SaaS Admin Portal            │  │  Admin Dashboard            │  │  │
│  │  │  /tenants, /subscriptions,    │  │  /branches, /vehicles,      │  │  │
│  │  │  /billing, /platform-reports  │  │  /bookings, /customers,     │  │  │
│  │  │  (Super Admin only)           │  │  /reports, /settings        │  │  │
│  │  │                               │  │  (BO — Staff & Managers)    │  │  │
│  │  │                               │  │  Mobile-friendly / Responsive│  │  │
│  │  └────────────────────────────────┘  └────────────────────────────┘  │  │
│  │                                                                      │  │
│  │  Angular CLI, Standalone Components, Signals, RxJS                   │  │
│  │  Angular Material / PrimeNG                                          │  │
│  └──────────────────────────────────────────────────────────────────────┘  │
│                              │                                               │
│                              ▼                                               │
│  ┌─────────────────────────────────────────────────────────────────────────┐
│  │                  Shared Frontend Layer (cross-cutting)                  │
│  │  ┌──────────────────────┐  ┌────────────────────┐  ┌──────────────────┐  │
│  │  │  HTTP Interceptors   │  │  Auth Guard        │  │  Shared Types     │  │
│  │  │  (JWT, Error handling)│  │  (Route guards,    │  │  (DTO contracts   │  │
│  │  │                      │  │   Role validation) │  │   OpenAPI gen)    │  │
│  │  └──────────────────────┘  └────────────────────┘  └──────────────────┘  │
│  │                                                                         │
│  │  ┌──────────────────────────────────────────────────────────────────┐  │
│  │  │  @car-rental/ui (shared component library, optional)             │  │
│  │  │  Button, Modal, Table, Form inputs, Toast, Date picker           │  │
│  │  │  - Publish dạng package nội bộ (npm workspace hoặc Verdaccio)    │  │
│  │  └──────────────────────────────────────────────────────────────────┘  │
│  └─────────────────────────────────────────────────────────────────────────┘
│                              │
│                              ▼ (HTTP/REST + JWT)
│                       API Gateway (Spring)
└─────────────────────────────────────────────────────────────────────────────┘
```

### 4.1 Admin Frontend (Angular)

Cấu trúc module chính:

```
src/app/
├── core/                      # Singleton services, guards, interceptors
│   ├── auth/                  # AuthService, AuthGuard, RoleGuard
│   ├── http/                  # HTTP interceptors (JWT, Tenant, Error)
│   ├── tenant/                # TenantContext, TenantResolver
│   └── api/                   # Generated từ OpenAPI (orval/ng-openapi)
├── shared/                    # Reusable components, pipes, directives
│   ├── ui/                    # Button, Input, Modal, Table, Toast
│   ├── forms/                 # ReactiveForm helpers, validators
│   └── layout/                # Header, Sidebar, Footer
├── features/                  # Feature modules (lazy-loaded)
│   ├── saas-admin/            # SaaS Admin Portal features
│   │   ├── tenants/
│   │   ├── subscriptions/
│   │   ├── billing/
│   │   └── platform-reports/
│   └── admin/                 # Admin Dashboard features
│       ├── branches/
│       ├── vehicles/
│       ├── bookings/
│       ├── customers/
│       ├── reports/
│       └── settings/
├── app.config.ts              # Standalone bootstrap, providers
├── app.routes.ts              # Top-level routes (lazy loading)
└── app.component.ts           # Root component
```

## 5. Database Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                        PostgreSQL - Multi-tenant                            │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                        SCHEMA: public                               │    │
│  │                                                                      │    │
│  │  ┌─────────────────┐    ┌─────────────────┐                       │    │
│  │  │    tenants      │    │   vehicle_types │                       │    │
│  │  │  (Tenant chính) │    │ (Loại xe/mức giá)│                       │    │
│  │  └────────┬────────┘    └────────┬────────┘                       │    │
│  │           │                        │                                 │    │
│  │           │    ┌───────────────────┼───────────────────┐            │    │
│  │           │    │                   │                   │            │    │
│  │           ▼    ▼                   ▼                   ▼            │    │
│  │  ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐│    │
│  │  │    branches     │    │    vehicles     │    │  pricing_rules  ││    │
│  │  │  (Chi nhánh)    │    │     (Xe)        │    │   (Giá)         ││    │
│  │  └────────┬────────┘    └────────┬────────┘    └─────────────────┘│    │
│  │           │                        │                                 │    │
│  │           │              ┌─────────┴─────────┐                      │    │
│  │           │              │                   │                      │    │
│  │           ▼              ▼                   ▼                      │    │
│  │  ┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐        │    │
│  │  │    bookings     │ │    customers    │ │     users       │        │    │
│  │  │   (Đặt xe)      │ │   (Khách hàng)   │ │   (Nhân viên)    │        │    │
│  │  └────────┬────────┘ └─────────────────┘ └─────────────────┘        │    │
│  │           │                                                        │    │
│  │           │    ┌─────────────────┐                                 │    │
│  │           └────│    payments      │                                 │    │
│  │                │   (Thanh toán)   │                                 │    │
│  │                └─────────────────┘                                 │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     INDEX STRATEGY                                    │    │
│  │                                                                      │    │
│  │  tenant_id (Foreign Key) ──► B-tree Index                            │    │
│  │  status (Enum) ──────────► B-tree Index                              │    │
│  │  created_at (Timestamp) ─► B-tree Index                              │    │
│  │  license_plate (String) ─► Unique Index                              │    │
│  │                                                                      │    │
│  │  Composite Indexes:                                                  │    │
│  │  - idx_vehicles_tenant_status (tenant_id, status)                   │    │
│  │  - idx_bookings_tenant_dates (tenant_id, pickup_date, return_date)   │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 6. Security Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Security Flow                                      │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     1. Authentication                                │    │
│  │                                                                      │    │
│  │   User ──► Login Request ──► AuthController                         │    │
│  │                              │                                       │    │
│  │                              ▼                                       │    │
│  │                        AuthService                                   │    │
│  │                              │                                       │    │
│  │                   ┌──────────┴──────────┐                            │    │
│  │                   ▼                     ▼                            │    │
│  │            Validate Credentials    Generate JWT                      │    │
│  │                   │                     │                            │    │
│  │                   │            ┌────────┴────────┐                   │    │
│  │                   │            │ access_token    │                   │    │
│  │                   │            │ refresh_token   │                   │    │
│  │                   │            │ (expires: 1h)  │                   │    │
│  │                   │            └─────────────────┘                   │    │
│  │                   │                     │                            │    │
│  │                   └──────────┬──────────┘                            │    │
│  │                              │                                       │    │
│  │                              ▼                                       │    │
│  │                        Response ◄──── JWT sent to client            │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     2. Request Authorization                         │    │
│  │                                                                      │    │
│  │   Request + JWT ──► JwtAuthFilter                                    │    │
│  │                          │                                           │    │
│  │                          ▼                                           │    │
│  │                    Extract JWT                                       │    │
│  │                          │                                           │    │
│  │                          ▼                                           │    │
│  │                    Validate JWT                                      │    │
│  │                          │                                           │    │
│  │                          ▼                                           │    │
│  │              ┌─────────────────────┐                                 │    │
│  │              │  Extract Claims:     │                                 │    │
│  │              │  - tenant_id        │                                 │    │
│  │              │  - branch_ids       │                                 │    │
│  │              │  - user_id          │                                 │    │
│  │              │  - role             │                                 │    │
│  │              └─────────────────────┘                                 │    │
│  │                          │                                           │    │
│  │                          ▼                                           │    │
│  │               TenantContext.set(tenant_id, branch_ids)               │    │
│  │                          │                                           │    │
│  │                          ▼                                           │    │
│  │                    SecurityContext.set(auth)                          │    │
│  │                          │                                           │    │
│  │                          ▼                                           │    │
│  │                    Controller ◄──── Proceed                          │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                     3. Data Access (Tenant Isolation)                │    │
│  │                                                                      │    │
│  │   Service ──► Repository.findAll()                                   │    │
│  │                    │                                                 │    │
│  │                    ▼                                                 │    │
│  │   ┌──────────────────────────────────────────────┐                   │    │
│  │   │  BaseRepositoryInterceptor                   │                   │    │
│  │   │  Query: SELECT * FROM vehicles              │                   │    │
│  │   │  WHERE tenant_id = :currentTenantId         │                   │    │
│  │   │    AND branch_id IN (:assignedBranchIds)    │                   │    │
│  │   └──────────────────────────────────────────────┘                   │    │
│  │                    │                                                 │    │
│  │                    ▼                                                 │    │
│  │     Filtered Results ◄──── Chỉ data của Tenant + Branch được gán    │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 7. Deployment Architecture

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                         Production Deployment                              │
│                                                                              │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                        CDN (CloudFlare/AWS CloudFront)              │    │
│  │              Static Assets, SSL Termination, Cache                   │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
│                                    │                                        │
│                                    ▼                                        │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                    Load Balancer (AWS ALB / Nginx)                   │    │
│  │                    - Health Check                                    │    │
│  │                    - SSL Offload                                     │    │
│  │                    - Rate Limiting                                   │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
│                                    │                                        │
│        ┌───────────────────────────┼───────────────────────────┐          │
│        │                           │                           │          │
│        ▼                           ▼                           ▼          │
│  ┌─────────────┐           ┌─────────────┐           ┌─────────────┐    │
│  │   API Pod   │           │   API Pod   │           │   API Pod   │    │
│  │  (Spring)  │           │  (Spring)  │           │  (Spring)  │    │
│  └─────────────┘           └─────────────┘           └─────────────┘    │
│        │                           │                           │          │
│        └───────────────────────────┼───────────────────────────┘          │
│                                    │                                        │
│                                    ▼                                        │
│  ┌─────────────────────────────────────────────────────────────────────┐    │
│  │                      Docker (single instance, MVP)                    │    │
│  │                      - Docker Compose cho local dev                  │    │
│  │                      - Single instance production (đủ cho quy mô     │    │
│  │                        nhà xe vừa & nhỏ)                             │    │
│  │                      - K8s / auto-scale → Phase 2 khi cần           │    │
│  └─────────────────────────────────────────────────────────────────────┘    │
│                                    │                                        │
│        ┌───────────────────────────┼───────────────────────────┐          │
│        │                           │                           │          │
│        ▼                           ▼                           ▼          │
│  ┌─────────────┐           ┌─────────────┐           ┌─────────────┐    │
│  │ PostgreSQL  │           │    Redis    │           │    MinIO    │    │
│  │  Primary +  │           │   Cluster   │           │   (Files)   │    │
│  │  Replica    │           │             │           │             │    │
│  └─────────────┘           └─────────────┘           └─────────────┘    │
│                                                                              │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Component Legend

| Symbol | Meaning |
|--------|---------|
| `┌───┐` | Container/Pod |
| `│` | Data flow |
| `▼` | Direction (down) |
| `*` | Multiple instances |
