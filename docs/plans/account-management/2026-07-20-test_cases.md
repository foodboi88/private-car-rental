# Test Cases: Account Management, Authentication, and Tenant Selection

Dưới đây là danh sách 25 test case chi tiết bao gồm Happy Paths, Edge Cases và các kịch bản Bảo mật/Phân quyền để bạn có thể sử dụng để kiểm thử toàn diện các luồng nghiệp vụ.

---

## I. Nhóm 1: Tạo tài khoản (Account Creation)

### TC-01: Tạo tài khoản STAFF hợp lệ với 1 chi nhánh
- **Mô tả**: Tenant Admin tạo tài khoản nhân viên mới (Role STAFF = 2) và gán cho 1 chi nhánh hợp lệ thuộc tenant của mình.
- **Dữ liệu đầu vào**: 
  - Email: `staff1@gmail.com` (chưa tồn tại trong hệ thống)
  - Role: `2` (STAFF)
  - BranchIds: `[branch_id_1]` (chi nhánh hợp lệ)
- **Kết quả mong đợi**: HTTP 200 OK. Tài khoản mới được tạo, mật khẩu được băm, liên kết User-Tenant được thiết lập với role STAFF, chi nhánh được gán đúng.

### TC-02: Tạo tài khoản STAFF hợp lệ với nhiều chi nhánh (Deduplicated)
- **Mô tả**: Tenant Admin tạo tài khoản STAFF và gán cho nhiều chi nhánh, trong đó có chi nhánh bị trùng lặp trong request.
- **Dữ liệu đầu vào**:
  - Email: `staff2@gmail.com`
  - Role: `2`
  - BranchIds: `[branch_id_1, branch_id_2, branch_id_1]`
- **Kết quả mong đợi**: HTTP 200 OK. Tài khoản được tạo thành công, các chi nhánh gán cho STAFF được tự động loại bỏ trùng lặp (distinct) còn `[branch_id_1, branch_id_2]`.

### TC-03: Tạo tài khoản SALE hợp lệ (Không có chi nhánh)
- **Mô tả**: Tenant Admin tạo tài khoản cộng tác viên (Role SALE = 3) và không gán cho chi nhánh nào.
- **Dữ liệu đầu vào**:
  - Email: `sale1@gmail.com`
  - Role: `3` (SALE)
  - BranchIds: `[]` hoặc `null`
- **Kết quả mong đợi**: HTTP 200 OK. Tài khoản được tạo thành công với role SALE, không gán chi nhánh.

### TC-04: Thất bại khi tạo tài khoản STAFF không gán chi nhánh
- **Mô tả**: Tạo tài khoản STAFF nhưng không gán chi nhánh nào.
- **Dữ liệu đầu vào**:
  - Email: `staff_fail@gmail.com`, Role: `2`, BranchIds: `[]`
- **Kết quả mong đợi**: HTTP 400 Bad Request. Thông báo lỗi: `"Staff account must be assigned to at least one branch"`.

### TC-05: Thất bại khi tạo tài khoản SALE nhưng lại gán chi nhánh
- **Mô tả**: Tạo tài khoản SALE nhưng lại truyền danh sách chi nhánh trong request.
- **Dữ liệu đầu vào**:
  - Email: `sale_fail@gmail.com`, Role: `3`, BranchIds: `[branch_id_1]`
- **Kết quả mong đợi**: HTTP 400 Bad Request. Thông báo lỗi: `"Sale account must not be assigned to any branch"`.

### TC-06: Thất bại khi email không đúng định dạng
- **Mô tả**: Truyền email sai định dạng RFC.
- **Dữ liệu đầu vào**: `email: "invalid-email"`, các trường khác hợp lệ.
- **Kết quả mong đợi**: HTTP 400 Bad Request. Validation báo lỗi email không hợp lệ.

### TC-07: Thất bại khi mật khẩu yếu
- **Mô tả**: Mật khẩu không chứa cả chữ và số hoặc dưới 8 ký tự.
- **Dữ liệu đầu vào**: `password: "12345678"` (thiếu chữ) hoặc `"abcdefgh"` (thiếu số), hoặc `"abc12"` (ngắn hơn 8 ký tự).
- **Kết quả mong đợi**: HTTP 400 Bad Request. Validation báo lỗi mật khẩu bắt buộc tối thiểu 8 ký tự và chứa cả chữ lẫn số.

### TC-08: Thất bại khi số điện thoại không hợp lệ
- **Mô tả**: Số điện thoại không bắt đầu bằng số 0, hoặc không đủ/thừa chữ số (yêu cầu 10-11 chữ số).
- **Dữ liệu đầu vào**: `phone: "1234567890"` (không bắt đầu bằng 0), hoặc `"098765"` (quá ngắn), hoặc `"098765432123"` (quá dài).
- **Kết quả mong đợi**: HTTP 400 Bad Request. Validation báo lỗi định dạng số điện thoại.

### TC-09: Thất bại khi họ tên trống
- **Mô tả**: Bỏ trống trường họ tên (`fullName`).
- **Dữ liệu đầu vào**: `fullName: ""`.
- **Kết quả mong đợi**: HTTP 400 Bad Request. Validation báo lỗi họ tên không được để trống.

### TC-10: Bảo mật - Thất bại khi gán chi nhánh thuộc Tenant khác (IDOR Prevention)
- **Mô tả**: Tenant Admin cố tình truyền vào danh sách chi nhánh thuộc sở hữu của một doanh nghiệp (Tenant) khác.
- **Dữ liệu đầu vào**: `branchIds: [branch_id_of_another_tenant]`.
- **Kết quả mong đợi**: HTTP 403 Forbidden. Thông báo lỗi: `"One or more branches do not belong to this tenant"`.

### TC-11: Liên kết tài khoản (Linking Account) khi email đã tồn tại ở Tenant khác
- **Mô tả**: Tạo tài khoản với email đã tồn tại trên hệ thống (do Tenant khác tạo trước đó), thực hiện ánh xạ tài khoản này vào Tenant hiện tại thay vì tạo bản ghi User mới.
- **Dữ liệu đầu vào**: Email: `shared-user@gmail.com` (đã có trong DB toàn hệ thống nhưng chưa thuộc Tenant này).
- **Kết quả mong đợi**: HTTP 200 OK. Hệ thống bỏ qua việc băm mật khẩu và tạo User mới, chỉ thực hiện liên kết User đã có vào Tenant mới với Role và Branch tương ứng. Thông tin cá nhân (fullName, phone) của User gốc được giữ nguyên không thay đổi.

### TC-12: Trùng lặp - Thất bại khi email đã tồn tại trong chính Tenant hiện tại
- **Mô tả**: Tạo tài khoản mới trùng email với một tài khoản đã là thành viên của doanh nghiệp hiện tại.
- **Dữ liệu đầu vào**: Email trùng với tài khoản STAFF hiện tại của Tenant.
- **Kết quả mong đợi**: HTTP 400 Bad Request. Thông báo lỗi: `"Account with this email already exists in your organization"`.

---

## II. Nhóm 2: Phân công lại Role và Branch (Role & Branch Modification)

### TC-13: Chuyển đổi từ STAFF sang SALE thành công
- **Mô tả**: Tenant Admin chuyển đổi chức vụ của một STAFF hiện tại thành SALE.
- **Dữ liệu đầu vào**: Role mới: `3` (SALE), BranchIds: `[]`.
- **Kết quả mong đợi**: HTTP 200 OK. Role của nhân viên đổi thành SALE và toàn bộ chi nhánh cũ gán cho nhân viên này bị thu hồi (delete khỏi bảng UserBranch).

### TC-14: Chuyển đổi từ SALE sang STAFF thành công
- **Mô tả**: Tenant Admin chuyển đổi chức vụ của một SALE hiện tại thành STAFF và gán chi nhánh mới.
- **Dữ liệu đầu vào**: Role mới: `2` (STAFF), BranchIds: `[branch_id_1]`.
- **Kết quả mong đợi**: HTTP 200 OK. Role đổi thành STAFF, hệ thống tạo bản ghi liên kết chi nhánh mới thành công.

### TC-15: Thất bại khi đổi thông tin của Tenant Administrator
- **Mô tả**: Tenant Admin cố gắng thay đổi vai trò hoặc chi nhánh của tài khoản Tenant Admin khác (hoặc chính mình).
- **Dữ liệu đầu vào**: Đích danh `userId` của Tenant Admin.
- **Kết quả mong đợi**: HTTP 400 Bad Request. Thông báo lỗi: `"Cannot modify role or branch assignment of a Tenant Administrator"`.

### TC-16: Bảo mật - Thất bại khi cập nhật chi nhánh của Tenant khác
- **Mô tả**: Khi chuyển vai trò sang STAFF, truyền chi nhánh thuộc Tenant khác.
- **Dữ liệu đầu vào**: `branchIds` chứa ID chi nhánh của Tenant khác.
- **Kết quả mong đợi**: HTTP 403 Forbidden. Thông báo lỗi: `"One or more branches do not belong to this tenant"`.

---

## III. Nhóm 3: Lấy danh sách tài khoản (Get Account List)

### TC-17: Tenant Admin lấy danh sách tài khoản thành công
- **Mô tả**: Người dùng có role `TENANT_ADMIN` gửi yêu cầu xem danh sách tài khoản của doanh nghiệp mình.
- **Kết quả mong đợi**: HTTP 200 OK. Trả về đúng danh sách các tài khoản thuộc Tenant của Admin đó (không bị lẫn dữ liệu của Tenant khác). Mỗi tài khoản trả về đầy đủ: userId, email, fullName, phone, role, active, và list branchIds tương ứng.

### TC-18: Bảo mật - Phân quyền lấy danh sách tài khoản
- **Mô tả**: Nhân viên thông thường (STAFF hoặc SALE) cố gắng truy cập API lấy danh sách tài khoản.
- **Kết quả mong đợi**: HTTP 403 Forbidden. Từ chối truy cập.

---

## IV. Nhóm 4: Đăng nhập & Chọn Tenant (Login & Tenant Selection)

### TC-19: Đăng nhập thành công với thông tin chính xác
- **Mô tả**: Người dùng đăng nhập bằng Email và Mật khẩu chính xác.
- **Kết quả mong đợi**: HTTP 200 OK. Trả về JWT Access Token hợp lệ, chứa các claims như userId, email, và danh sách các tenant được liên kết.

### TC-20: Đăng nhập thất bại khi sai thông tin credentials
- **Mô tả**: Đăng nhập bằng email không tồn tại hoặc mật khẩu sai.
- **Kết quả mong đợi**: HTTP 401 Unauthorized. Thông báo lỗi sai thông tin đăng nhập.

### TC-21: Đăng nhập thất bại đối với tài khoản bị khóa (Inactive)
- **Mô tả**: Một tài khoản đã bị Tenant Admin khóa (`active = false`) cố gắng đăng nhập.
- **Kết quả mong đợi**: HTTP 401 Unauthorized. Thông báo tài khoản đã bị khóa.

### TC-22: Đăng nhập và tự động gán Tenant Context (Người dùng thuộc 1 Tenant)
- **Mô tả**: Người dùng chỉ thuộc về duy nhất một công ty/doanh nghiệp tiến hành đăng nhập và gọi API.
- **Kết quả mong đợi**: JWT token trả về tự động đính kèm `tenantId` tương ứng. Khi gọi các API nghiệp vụ, TenantContext tự động nhận dạng doanh nghiệp này mà không cần người dùng chọn thủ công.

### TC-23: Lựa chọn Tenant đối với tài khoản thuộc nhiều doanh nghiệp (Multi-tenant User)
- **Mô tả**: Người dùng được liên kết vào nhiều Tenant khác nhau (sau khi được link ở TC-11) tiến hành lựa chọn Tenant muốn làm việc khi đăng nhập.
- **Dữ liệu đầu vào**: Header hoặc query parameter chọn `tenantId` cụ thể trong danh sách liên kết của mình.
- **Kết quả mong đợi**: HTTP 200 OK. JWT Token mới được sinh ra chứa đúng `tenantId` đã chọn. Mọi truy vấn dữ liệu sau đó sẽ bị giới hạn cô lập trong Tenant này.

### TC-24: Thất bại khi chọn Tenant mà mình không phải là thành viên
- **Mô tả**: Người dùng cố tình truyền lên `tenantId` của một công ty khác mà tài khoản của họ không liên kết.
- **Kết quả mong đợi**: HTTP 403 Forbidden hoặc HTTP 401 Unauthorized. Hệ thống từ chối cấp token/context làm việc đối với tenant đó.

### TC-25: Xác thực Tenant Context trên mọi API (Tenant Isolation Enforcement)
- **Mô tả**: Gửi một request API nghiệp vụ (ví dụ: tạo tài khoản) mà không kèm JWT token hoặc token không có claim `tenantId`.
- **Kết quả mong đợi**: HTTP 401 Unauthorized hoặc HTTP 400 Bad Request. Báo lỗi `"Tenant context is required"`.
