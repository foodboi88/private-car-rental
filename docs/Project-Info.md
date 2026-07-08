# Project Info - Car Rental SaaS

**Cập nhật:** 06/07/2026 — Đồng bộ với kiến trúc Multi-Tenant-Multi-Branch và meeting note 03/07/2026.

## Mục lục
1. [Tổng quan](#1-tổng-quan)
2. [Công nghệ & Stack](#2-công-nghệ--stack)
3. [Kiến trúc tổng thể](#3-kiến-trúc-tổng-thể)
4. [Phân quyền & Vai trò](#4-phân-quyền--vai-trò)
5. [Frontend Apps](#5-frontend-apps)
6. [MVP Scope](#6-mvp-scope)
7. [Dịch vụ bên ngoài](#7-dịch-vụ-bên-ngoài)
8. [Tài liệu liên quan](#8-tài-liệu-liên-quan)

---

## 1. Tổng quan

**Car Rental SaaS** là nền tảng quản lý cho thuê xe dạng SaaS (Software-as-a-Service), phục vụ nhiều nhà xe (tenant) trên cùng một hệ thống. Mỗi nhà xe có thể có nhiều chi nhánh (branch), tự quản lý fleet, giá, nhân viên và booking riêng.

### 1.1 Mục tiêu

- Thay thế Excel/sổ tay trong quản lý cho thuê xe tại các nhà xe vừa & nhỏ
- Tối ưu thao tác tại quầy: tạo booking, giao xe, nhận xe, thu tiền — dưới 3 phút
- Hỗ trợ mobile-friendly để nhân viên thao tác được trên điện thoại khi ra ngoài

### 1.2 Khách hàng mục tiêu

- Nhà xe tự lái (self-drive rental) quy mô nhỏ (1-2 chi nhánh, <50 xe)
- Mở rộng lên chuỗi lớn (50+ xe, 3+ chi nhánh) ở Phase 2

### 1.3 Thông tin dự án

| Thông tin | Giá trị |
|-----------|---------|
| **Tên dự án** | Car Rental SaaS |
| **Đội ngũ** | 3 lập trình viên (part-time 30-40%) |
| **Backend** | Java 17+, Spring Boot 3.x |
| **Frontend** | Angular 17+ |
| **Database** | PostgreSQL (single instance, shared schema + tenant_id) |
| **Auth** | JWT (access + refresh token) |
| **Phân quyền** | RBAC + ABAC |
| **Deploy** | Docker (single instance, MVP) |

---

## 2. Công nghệ & Stack

### 2.1 Backend

| Thành phần | Công nghệ | Ghi chú |
|------------|-----------|---------|
| **Ngôn ngữ** | Java 17+ | LTS, ổn định |
| **Framework** | Spring Boot 3.x | JPA, Security, Validation, AOP |
| **API Docs** | OpenAPI / Swagger | Sinh từ annotation |
| **Migration** | Flyway | Version control cho DB schema |
| **Auth** | Spring Security + JWT | Stateless, HttpOnly refresh cookie |
| **Concurrency** | Hold Engine | SELECT FOR UPDATE + hold timer, thay Redis cho MVP |
| **File Storage** | MinIO / S3 | Ảnh xe, ảnh giấy tờ, hóa đơn |
| **Build** | Maven | Quản lý dependency |

### 2.2 Frontend

| Thành phần | Công nghệ | Ghi chú |
|------------|-----------|---------|
| **Framework** | Angular 17+ | Standalone components, Signals, RxJS |
| **UI Library** | Angular Material / PrimeNG | Component có sẵn, responsive |
| **State** | Signals + RxJS | Không dùng store library nặng |
| **API Client** | OpenAPI generator | Tự động sinh từ Swagger spec |
| **Build** | Angular CLI | Mono-repo workspace |

### 2.3 Infrastructure

| Thành phần | Công nghệ | Ghi chú |
|------------|-----------|---------|
| **Database** | PostgreSQL 15+ | RLS enabled, shared schema |
| **Deploy MVP** | Docker Compose | Single instance, đủ cho nhà xe nhỏ |
| **CI/CD** | GitHub Actions (dự kiến) | Build → Test → Deploy |
| **Monitor** | Spring Actuator | Health check, metrics |

---

## 3. Kiến trúc tổng thể

### 3.1 Single Domain - Multi Tenant

Toàn bộ hệ thống chạy trên **1 domain duy nhất** (vd: `app.carrental-saas.com`). Không dùng subdomain để phân biệt tenant.

- User đăng nhập tập trung → hệ thống tra danh sách Tenant user thuộc về
- Nếu 1 Tenant → tự động vào dashboard
- Nếu nhiều Tenant → hiển thị **Tenant Picker** để chọn
- Sau khi chọn, JWT chứa `tenant_id` + `branch_ids` + `role`
- Có thể **Switch Tenant** không cần re-login

### 3.2 Multi-Tenant + Multi-Branch

```
┌──────────────────────────────────────────────┐
│              SaaS Platform                    │
│         (Single Domain, Shared DB)            │
└──────────────────────┬───────────────────────┘
                       │
       ┌───────────────┼───────────────┐
       ▼               ▼               ▼
┌─────────────┐ ┌─────────────┐ ┌─────────────┐
│  Tenant A   │ │  Tenant B   │ │  Tenant C   │
│ "RentCar VN"│ │"Xe Điện SG" │ │"Taxi NT"    │
└──────┬──────┘ └──────┬──────┘ └──────┬──────┘
       │               │               │
  ┌────┴────┐     ┌────┴────┐     ┌────┴────┐
  │Branch A1│     │Branch B1│     │Branch C1│
  │Branch A2│     │Branch B2│     │Branch C2│
  └─────────┘     └─────────┘     └─────────┘
```

- **Tenant** = Công ty cho thuê xe (khách hàng của SaaS)
- **Branch** = Chi nhánh của công ty đó
- Data cô lập qua `tenant_id` column + PostgreSQL RLS

### 3.3 High-Level Components

```
Clients:     [SaaS Admin Portal]   [Admin Dashboard (Mobile-friendly)]
                       │                      │
                       └──────────┬───────────┘
                                  ▼
Gateway:                   Nginx / Gateway
                        (JWT Auth, Tenant Context,
                         Rate Limit, CORS)
                                  │
                                  ▼
Backend:               Spring Boot Monolith
                   (Auth, Tenant, Branch, Vehicle,
                    Booking, Payment, Pricing, Report)
                                  │
                                  ▼
Data:           [PostgreSQL]   [Hold Engine]   [MinIO/S3]
```

### 3.4 Các quyết định kiến trúc quan trọng

| Quyết định | Lý do |
|------------|-------|
| **Single domain** (không subdomain) | Đơn giản hóa deploy, không cần wildcard SSL, tenant picker đủ dùng cho nhà xe nhỏ |
| **Shared DB + tenant_id** | Chi phí thấp, dễ bảo trì, đủ cô lập cho ~1000 tenants |
| **Hold Engine thay Redis** | Redis overkill cho quy mô nhà xe vừa & nhỏ, Hold cơ chế giữ chỗ giải quyết đúng bài toán concurrent booking |
| **Single instance Docker** | Không cần scale ngang MVP, Docker Compose đủ cho dev và production nhỏ |
| **N-N User-Tenant** | Một người có thể làm việc cho nhiều nhà xe, tránh trùng lặp tài khoản |
| **JWT chứa branch_ids** | Không cần DB lookup mỗi request để biết user thuộc branch nào |
| **Không có web public** | Nhà xe đã có Zalo/Facebook để tiếp cận khách, nhân viên tạo booking từ BO |

---

## 4. Phân quyền & Vai trò

### 4.1 Role System

| Role | Phạm vi | Mô tả |
|------|---------|-------|
| **SUPER_ADMIN** | Toàn hệ thống | Quản lý SaaS: tenant, subscription, billing, audit. Bypass RLS. |
| **TENANT_ADMIN** | 1 Tenant | Full quyền trong tenant: CRUD Branch, Vehicle, User, Booking, Report |
| **BRANCH_MANAGER** | 1+ Branch được gán | Quản lý branch: CRUD Vehicle, Booking, Staff của branch đó |
| **STAFF** | 1+ Branch được gán | Tác nghiệp: tạo Booking, giao/nhận xe, thu tiền |

### 4.2 Permission Matrix

| Hành động | SUPER_ADMIN | TENANT_ADMIN | BRANCH_MANAGER | STAFF |
|-----------|-------------|--------------|----------------|-------|
| Quản lý Tenant/Subscription | RW | - | - | - |
| Quản lý Branch | RW (all) | RW | R | R |
| Quản lý Vehicle | RW (all) | RW | RW (own branch) | R (own branch) |
| Quản lý User/Staff | RW (all) | RW | R | - |
| Tạo Booking | RW (all) | RW | RW | RW |
| Hủy Booking | RW (all) | RW | RW | - |
| Giao/Nhận xe | - | RW | RW | RW |
| Xem Report | RW (all) | RW | R | - |
| Cấu hình giá | - | RW | - | - |
| Cấu hình hệ thống | RW | - | - | - |

### 4.3 Mô hình User-Tenant-Branch

```
users (identity tập trung)
  │
  ├── user_tenants (N-N, kèm role: TENANT_ADMIN | BRANCH_MANAGER | STAFF)
  │     │
  │     └── user_branches (N-N, chỉ cho BRANCH_MANAGER & STAFF)
  │
  └── SUPER_ADMIN: lưu trực tiếp trên users, không cần user_tenants
```

---

## 5. Frontend Apps

Hệ thống gồm **2 frontend apps** dùng chung Angular workspace:

| App | Port (dev) | Người dùng | Mô tả |
|-----|------------|------------|-------|
| **SaaS Admin Portal** | 4200 | SUPER_ADMIN | Quản lý tenants, subscriptions, billing, platform reports |
| **Admin Dashboard** | 4201 | TENANT_ADMIN, BRANCH_MANAGER, STAFF | Quản lý branch, vehicle, booking, customer, report. Mobile-friendly / Responsive |

Cả 2 app dùng chung:
- Shared types (DTO contracts từ OpenAPI)
- Auth service + HTTP interceptors (JWT, error handling)
- Auth guards (role-based routing)
- UI component library (`@car-rental/ui`)

---

## 6. MVP Scope

### 6.1 Có trong MVP (Phase A + B)

- Auth: Login, Register, JWT, Refresh token, Tenant Picker, Switch Tenant
- Multi-tenant isolation: tenant_id + PostgreSQL RLS
- Branch management: CRUD branch
- Vehicle management: CRUD vehicle, status workflow
- Customer management: CRUD customer (lưu trong hệ thống, embed vào booking)
- Booking: Staff tạo booking từ BO, status workflow (pending → confirmed → in_progress → completed / cancelled)
- Giao/Nhận xe: Check-in/Check-out với km, fuel, ảnh
- Pricing: basePrice × dayMultiplier (weekday 1.0, weekend 1.2)
- Payment: Cash, bank_transfer, VietQR
- Report: Doanh thu ngày, fleet status, booking hôm nay
- Hold Engine: Giữ chỗ tạm thời, chống double-booking
- OCR: Quét CCCD/GPLX, biển số xe
- Responsive Admin Dashboard (mobile-friendly)

### 6.2 Lùi sang Phase 2

| Tính năng | Lý do |
|-----------|-------|
| Vehicle Transfer (điều phối xe) | Chỉ có giá trị với chuỗi 50+ xe, 3+ chi nhánh |
| SMS Notification | Tốn chi phí, giữ Email |
| Pricing Season/Holiday multipliers | Phức tạp, nhà xe tự chỉnh basePrice |
| Subscription đa bậc (BASIC/PRO/ENTERPRISE) | MVP chỉ cần FREE + PAID |
| Web đặt xe cho khách vãng lai | Nhà xe đã có Zalo/Facebook, staff tạo booking từ BO |
| Redis cache | Hold Engine giải quyết concurrency, cache chưa cần thiết |
| Docker horizontal scaling | Nhà xe nhỏ không cần |

### 6.3 Đã cắt vĩnh viễn

- **Customer Portal / Customer Login**: Không có tài khoản khách hàng độc lập. Thông tin khách lưu trực tiếp trong Booking.
- **Public Website cho khách tự đặt**: Không xây dựng.
- **SEO**: Không cần vì không có public website.

---

## 7. Dịch vụ bên ngoài

| Dịch vụ | Mục đích | Phase |
|---------|----------|-------|
| **SMTP / SendGrid** | Gửi email xác nhận booking | MVP |
| **Google Maps API** | Hiển thị địa điểm chi nhánh | MVP |
| **OCR Service** | Quét CCCD, GPLX, biển số | MVP |
| **VietQR** | Tạo mã QR thanh toán | MVP |
| **CloudFlare / CDN** | Static assets, SSL termination | Production |

---

## 8. Tài liệu liên quan

| Tài liệu | Nội dung |
|----------|----------|
| [Multi-Tenant-Multi-Branch.md](Multi-Tenant-Multi-Branch.md) | Kiến thức nền tảng về multi-tenant & multi-branch |
| [Architecture-Diagram.md](Architecture-Diagram.md) | Sơ đồ kiến trúc chi tiết |
| [Database-Schema.md](Database-Schema.md) | Thiết kế database schema |
| [API-Specification.md](API-Specification.md) | Đặc tả API endpoints |
| [Security-Design.md](Security-Design.md) | Thiết kế bảo mật, JWT, RBAC, RLS |
| [User-Flows.md](User-Flows.md) | Luồng người dùng & nghiệp vụ |
| [Roadmap.md](Roadmap.md) | Lộ trình phát triển |
| [meeting-note/03-07-2026.md](meeting-note/03-07-2026.md) | Biên bản họp định hướng kiến trúc |
