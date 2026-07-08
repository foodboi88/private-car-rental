# User Flows - Car Rental SaaS Platform

## Mục lục
1. [Tenant Onboarding Flow](#1-tenant-onboarding-flow)
2. [Tenant Daily Operations](#2-tenant-daily-operations)
3. [Booking Flow (Staff-driven)](#3-booking-flow-staff-driven)
4. [Tenant Login & Selection](#4-tenant-login--selection)
5. [Vehicle Transfer Flow](#5-vehicle-transfer-flow)
6. [Multi-tenant Isolation](#6-multi-tenant-isolation)

---

## 1. Tenant Onboarding Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    TENANT ONBOARDING FLOW                    │
└─────────────────────────────────────────────────────────────┘

1. ĐĂNG KÝ
 ├── Doanh nghiệp truy cập website → Landing page
 │   ├── Click "Đăng ký dùng thử" / "Bắt đầu miễn phí"
 │   ├── Điền thông tin:
 │   │   ├── Tên công ty
 │   │   ├── Email công ty
 │   │   ├── Số điện thoại
 │   │   ├── Password
 │   │   └── Quy mô fleet (5-20 xe, 20-50 xe, 50+ xe)
 │   └── Xác minh email → Active account

2. CHỌN GÓI DỊCH VỤ
 ├── Free: 1 chi nhánh, 10 xe, 50 bookings/tháng
 ├── Basic: 3 chi nhánh, 50 xe, 200 bookings/tháng
 ├── Pro: 10 chi nhánh, 200 xe, unlimited
 └── Enterprise: Custom - liên hệ sales
 └── Thanh toán subscription (nếu chọn Basic/Pro)

3. SETUP INITIAL
 ├── Tạo Central Branch (kho xe trung tâm)
 ├── Thêm các chi nhánh (nếu có)
 ├── Thêm loại xe (xe 4 chỗ, xe 7 chỗ...)
 ├── Setup bảng giá cơ bản
 └── Thêm nhân viên (admin, staff)

4. SẴN SÀNG
 └── Dashboard trống → Hướng dẫn thêm xe đầu tiên
```

---

## 2. Tenant Daily Operations

### 2.1 Branch Manager Flow

```
┌─────────────────────────────────────────────────────────────┐
│                    BRANCH MANAGER DAILY FLOW                 │
└─────────────────────────────────────────────────────────────┘

1. Đăng nhập → Dashboard chi nhánh
   └── Xem: Xe đang trống, Xe đang thuê, Lịch book hôm nay

2. QUẢN LÝ XE
 ├── Thêm xe mới (biển số, dòng xe, màu...)
 ├── Cập nhật trạng thái xe
 │   ├── available (sẵn sàng)
 │   ├── maintenance (bảo dưỡng)
 │   └── transferred (đang chuyển)
 └── Xem lịch sử xe

3. TIẾP NHẬN BOOKING
 ├── Xem danh sách booking mới
 ├── Xác nhận booking (kiểm tra xe available)
 ├── Request transfer từ Central (Phase 2)
 └── Gửi xác nhận cho khách (Email)

4. GIAO XE
 ├── Check-in xe khi khách đến
 ├── Kiểm tra tình trạng xe (ghi nhận tình trạng xe)
 ├── Cập nhật booking status = 'in_progress'
 └── In phiếu giao xe

5. NHẬN XE
 ├── Check-out xe khi khách trả
 ├── Kiểm tra tình trạng xe
 ├── Tính tiền (dựa trên ngày thực tế)
 ├── Thu tiền (tiền mặt/chuyển khoản)
 └── Cập nhật booking status = 'completed'

6. BÁO CÁO
 ├── Xem doanh thu ngày/tháng
 ├── Xem lịch sử giao dịch
 └── Export báo cáo Excel/PDF
```

### 2.2 Central Manager Flow

**Lưu ý:** Vehicle Transfer (điều phối xe) và Central Manager role được lùi sang Phase 2. MVP tập trung vào nhà xe nhỏ (1-2 chi nhánh, <50 xe).

```
CENTRAL MANAGER:
────────────────────────────
1. Dashboard trung tâm
   └── Xem tổng quan: Tất cả xe, xe đang ở chi nhánh nào

2. QUẢN LÝ TRANSFER
 ├── Xem request từ chi nhánh
 ├── Phê duyệt/từ chối transfer
 ├── Cập nhật trạng thái chuyển xe
 └── Track lịch sử chuyển xe

3. PHÂN BỔ XE
 ├── Xem fleet map (xe ở đâu)
 ├── Điều phối xe giữa các chi nhánh
 └── Lên kế hoạch bảo dưỡng định kỳ
```

### 2.3 SaaS Platform Operations Flow

```
┌─────────────────────────────────────────────────────────────┐
│                SAAS PLATFORM OPERATIONS FLOW                │
└─────────────────────────────────────────────────────────────┘

1. ĐĂNG NHẬP → SUPER ADMIN DASHBOARD
   └── Xem tổng quan: Số lượng Tenants, Doanh thu hệ thống, Trạng thái tài nguyên

2. QUẢN LÝ TENANTS (NHÀ XE)
 ├── Xem danh sách tất cả các tenants
 ├── Phê duyệt/kích hoạt tenant mới đăng ký
 ├── Khóa/Tạm ngưng tenant vi phạm điều khoản hoặc nợ phí
 └── Xem chi tiết thông tin, dung lượng sử dụng của từng tenant

3. QUẢN LÝ SUBSCRIPTION PLANS & BILLING
 ├── Cấu hình các gói dịch vụ (FREE, PAID)
 ├── Duyệt các yêu cầu thanh toán / gia hạn gói dịch vụ từ các tenants
 └── Tra cứu lịch sử thanh toán toàn hệ thống

4. CẤU HÌNH HỆ THỐNG & GIÁM SÁT
 ├── Cấu hình cổng thanh toán dùng chung
 ├── Giám sát logs hệ thống (System logs, Audit logs bảo mật)
 └── Cấu hình template thông báo (Email...)
```

---

## 3. Booking Flow (Staff-driven)

**Theo meeting 03/07/2026:** Không có web đặt xe cho khách vãng lai. Mọi Booking do **nhân viên nhà xe tạo từ BO** khi khách gọi điện / nhắn tin Zalo / Facebook / đến trực tiếp.

```
┌─────────────────────────────────────────────────────────────┐
│                 BOOKING FLOW (STAFF-DRIVEN)                 │
└─────────────────────────────────────────────────────────────┘

1. KHÁCH LIÊN HỆ
 ├── Gọi điện / Nhắn Zalo, Facebook cho nhà xe
 ├── Đến trực tiếp chi nhánh
 └── Nhân viên tiếp nhận yêu cầu thuê xe

2. NHÂN VIÊN TẠO BOOKING
 ├── Mở Admin Dashboard / Staff Mobile Web
 ├── Chọn chi nhánh (nếu staff được gán nhiều branch)
 ├── Kiểm tra Rental Calendar → Xe nào Available
 ├── Nhập thông tin khách vào form booking:
 │   ├── Họ tên, SĐT, Email
 │   ├── CCCD/GPLX (có thể dùng OCR quét nhanh)
 │   └── Ngày nhận xe & ngày trả xe
 ├── Chọn xe (biển số, loại xe)
 ├── Hệ thống tự động tính giá:
 │   ├── basePrice × ngày
 │   └── dayMultiplier (weekday 1.0 / weekend 1.2)
 └── Tạo booking → Status = 'pending'

3. XÁC NHẬN & CỌC
 ├── Nhân viên xác nhận booking với khách
 ├── Thu tiền cọc (tiền mặt / chuyển khoản)
 ├── Cập nhật booking status = 'confirmed'
 └── Gửi xác nhận qua Email/Zalo cho khách

4. GIAO XE (Check-out)
 ├── Khách đến chi nhánh nhận xe
 ├── Nhân viên kiểm tra giấy tờ gốc
 ├── Chụp ảnh xe + giấy tờ → Lưu vào booking
 ├── Ghi nhận: initial_km, fuel_level
 ├── Booking status = 'in_progress'
 └── Khách nhận xe + keys

5. TRẢ XE (Check-in)
 ├── Khách trả xe tại chi nhánh
 ├── Nhân viên kiểm tra tình trạng xe
 ├── Ghi nhận: final_km, fuel_level
 ├── Tính tiền final:
 │   ├── Số ngày thực tế × đơn giá
 │   ├── + Phí phạt trả muộn (nếu có)
 │   └── + Phí hư hỏng (nếu có)
 ├── Thu nốt tiền còn lại
 ├── Booking status = 'completed'
 └── In hóa đơn / phiếu trả xe
```

---

## 4. Tenant Login & Selection

```
┌─────────────────────────────────────────────────────────────┐
│                 TENANT LOGIN & SELECTION                     │
└─────────────────────────────────────────────────────────────┘

1. TRUY CẬP
 └── Mở trình duyệt → app.carrental-saas.com (single domain)

2. ĐĂNG NHẬP
 ├── Nhập email + password
 ├── Hệ thống xác thực tập trung (bảng users)
 └── Tra bảng user_tenants → Lấy danh sách Tenant user thuộc về

3. CHỌN TENANT
 ├── Nếu user thuộc 1 Tenant → Tự động vào dashboard
 └── Nếu user thuộc nhiều Tenant → Hiển thị Tenant Picker:
     ├── "RentCar VN" (TENANT_ADMIN)
     ├── "Xe Điện Sài Gòn" (STAFF)
     └── User chọn 1 → Hệ thống cấp JWT với tenant context

4. SWITCH TENANT (không re-login)
 ├── Đang ở Tenant A → Click avatar → "Chuyển nhà xe"
 ├── Chọn Tenant B → POST /auth/switch-tenant
 └── Hệ thống cấp JWT mới với tenant_id = B

5. PHÂN QUYỀN THEO BRANCH
 ├── JWT chứa branch_ids (các branch user được gán)
 ├── TENANT_ADMIN → Thấy tất cả branch trong tenant
 ├── BRANCH_MANAGER / STAFF → Chỉ thấy branch được gán
 └── Có thể chọn branch đang làm việc (Branch Context)
```

---

## 5. Vehicle Transfer Flow

**Lưu ý:** Tính năng điều phối xe (Vehicle Transfer) được lùi sang Phase 2. MVP tập trung vào nhà xe nhỏ (1-2 chi nhánh, <50 xe) — họ tự gọi điện điều phối, không cần module này.

```
┌─────────────────────────────────────────────────────────────┐
│                    VEHICLE TRANSFER FLOW                    │
└─────────────────────────────────────────────────────────────┘

1. BRANCH A NHẬN BOOKING NHƯNG KHÔNG CÓ XE
 │
 ▼
2. BRANCH A CHECK FLEET SIZE
 ├── Xe available >= threshold → Không cần transfer
 └── Xe available < threshold → Request transfer từ Central
 │
 ▼
3. CENTRAL NHẬN REQUEST
 ├── Check xe available tại kho
 ├── If có xe → Approve transfer
 └── If không có xe → Reject, notify Branch A
 │
 ▼
4. XE CHUYỂN TỪ CENTRAL → BRANCH A
 ├── Update vehicle.status = 'transferred'
 ├── Update vehicle.current_branch_id = Branch A
 ├── Create transfer record với timestamp
 └── Notify Branch A khi xe đến
 │
 ▼
5. BRANCH A XÁC NHẬN NHẬN XE
 ├── Update vehicle.status = 'available'
 └── Confirm booking với customer
```

---

## 6. Multi-tenant Isolation

### 5.1 Tenant Data Isolation

```
┌─────────────────────────────────────────────────────────────┐
│                    MULTI-TENANT ISOLATION                   │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    SHARED INFRASTRUCTURE                    │
│     (Same Database, Same APIs, Same Server, Same Domain)    │
└─────────────────────────────────────────────────────────────┘
 │
         ┌─────────────────────┼─────────────────────┐
         │                     │                     │
         ▼                     ▼                     ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│    TENANT A     │  │    TENANT B     │  │    TENANT C     │
│  "RentCar VN"   │  │  "Xe Điện Sài Gòn"│  │ "Taxi Nha Trang"│
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ Domain (branding)│  │ Domain (branding)│  │ Domain (branding)│
│ rentcar-vn.com  │  │ xediensg.com │  │ taxinhathang.com│
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ Truy cập qua    │  │ Truy cập qua    │  │ Truy cập qua    │
│ Tenant Picker   │  │ Tenant Picker   │  │ Tenant Picker   │
│ (cùng 1 domain) │  │ (cùng 1 domain) │  │ (cùng 1 domain) │
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ Customer A1     │  │ Customer B1     │  │ Customer C1     │
│ Customer A2     │  │ Customer B2     │  │ Customer C2     │
│ Customer A3     │  │ Customer B3     │  │ Customer C3     │
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ Branch A1       │  │ Branch B1       │  │ Branch C1       │
│ Branch A2       │  │ Branch B2       │  │ Branch C2       │
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ Xe: ABC-123     │  │ Xe: XYZ-789     │  │ Xe: QQQ-111     │
│ Xe: DEF-456     │  │ Xe: UVW-654     │  │ Xe: RRR-222     │
└─────────────────┘  └─────────────────┘  └─────────────────┘
```

### 5.2 Data Access Flow

```
Tất cả User truy cập cùng 1 domain (vd: app.carrental-saas.com):

1. Đăng nhập → POST /auth/login
      │
      ▼
2. Nếu User thuộc nhiều Tenant → Hiển thị Tenant Picker
   Nếu User thuộc 1 Tenant → Tự động chọn, cấp JWT
      │
      ▼
3. JWT chứa tenant_id + branch_ids + role
   Gọi API: GET /api/vehicles
      │ Header: Authorization: Bearer <jwt>
      ▼
4. JwtAuthFilter extract tenant_id từ JWT → TenantContext
      │
      ▼
5. Backend tự động filter tenant_id = 'A'
   Query: SELECT * FROM vehicles WHERE tenant_id = 'A'
      │
      ▼
6. Trả về chỉ xe của Tenant A ✓

Đổi Tenant (không cần re-login):
────────────────────────────────
POST /auth/switch-tenant { tenantId: "B" }
    │
    ▼
Backend kiểm tra User có quyền trong Tenant B
    │
    ▼
Cấp JWT mới với tenant_id = B, role trong Tenant B
    │
    ▼
Từ giây phút này, mọi API call đều filter tenant_id = 'B'
```

### 5.3 Tenant Comparison

| Aspect | Tenant A | Tenant B |
|--------|----------|----------|
| **Domain (branding)** | rentcar-vn.com | xediensg.com |
| **Truy cập hệ thống** | Cùng domain, chọn qua Tenant Picker | Cùng domain, chọn qua Tenant Picker |
| **Branding** | Logo, màu sắc riêng | Logo, màu sắc riêng |
| **Data** | Chỉ thấy data của A | Chỉ thấy data của B |
| **Khách hàng** | A1, A2, A3... | B1, B2, B3... |
| **Xe** | Xe A1, A2... | Xe B1, B2... |
| **Giá** | Tự quyết định | Tự quyết định |
| **Staff** | Nhân viên A | Nhân viên B |

---

## 7. User Roles & Permissions

| Role | Scope | Permissions |
|------|-------|-------------|
| **Super Admin** | Toàn hệ thống SaaS | Quản trị toàn sàn, quản lý tenant, subscription, xem log & báo cáo doanh thu toàn hệ thống |
| **Tenant Admin** | Toàn tenant | Quản lý subscription, thêm nhân viên, xem báo cáo |
| **Branch Manager** | 1+ chi nhánh được gán | Quản lý xe, booking, customer của chi nhánh được phân công |
| **Staff** | 1+ chi nhánh được gán | Tiếp nhận booking, giao xe, thu tiền |
| **Customer** | - | Đặt xe, xem lịch sử thuê |

---

## 8. Key Screens

### 8.1 Tenant-facing (Admin Dashboard + Staff Mobile Web)

| Screen | Purpose |
|--------|---------|
| Dashboard | Tổng quan KPIs |
| Branch management | CRUD chi nhánh |
| Vehicle management | CRUD xe, status |
| Booking management | Danh sách booking, cập nhật status |
| Customer management | Danh sách khách hàng |
| Pricing management | Setup bảng giá |
| Transfer management | Request/approve transfer |
| Reports | Doanh thu, thống kê |
| Settings | Tenant info, users, subscription |

### 8.2 SaaS Admin-facing (Super Admin Portal)

| Screen | Purpose |
|--------|---------|
| Overview Dashboard | Tổng quan KPIs toàn hệ thống (Doanh thu SaaS, Active Tenants...) |
| Tenant Directory | Quản lý danh sách các nhà xe đăng ký hệ thống (Kích hoạt/Tạm khóa) |
| Subscription Configurations | Thiết lập và quản lý cấu hình các gói dịch vụ (FREE/BASIC/PRO...) |
| Billing & Payments | Duyệt và đối soát các giao dịch thanh toán gói dịch vụ của các Tenant |
| Global Settings | Cấu hình tham số hệ thống dùng chung (Cổng thanh toán, Email/SMS Gateway...) |
| System Logs & Audits | Theo dõi lịch sử thao tác của các Tenant Admin và các log nghiệp vụ quan trọng |
