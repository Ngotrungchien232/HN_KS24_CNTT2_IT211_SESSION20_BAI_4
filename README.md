# Hệ thống quản lý tiến độ & Bảo mật học trực tuyến (E-learning Platform)

Dự án được xây dựng bằng Spring Boot, Spring Security, Spring Data JPA, OpenFeign và sử dụng MySQL database. Các thao tác duyệt và tính toán dữ liệu đều sử dụng Java Stream API, không dùng mảng.

## 1. Cơ chế chặn Token đã bị đăng xuất ở tầng Filter

Hệ thống áp dụng cơ chế bảo mật kết hợp giữa Access Token (Stateless) và Refresh Token (Stateful lưu trong DB) để vừa đảm bảo hiệu năng vừa có thể thu hồi phiên đăng nhập lập tức khi người dùng đăng xuất:

1. **Cấp phát Token (Đăng nhập):**
   - Khi sinh viên đăng nhập thành công, hệ thống tạo cặp Access Token (thời hạn 15 phút) và Refresh Token (thời hạn 14 ngày).
   - Refresh Token được lưu xuống bảng `student_token` với cờ `is_revoked = false` và `is_expired = false`.
   - Access Token được đính kèm chuỗi Refresh Token trong phần Claims của nó dưới dạng trường `refreshToken`.

2. **Kiểm tra Token ở tầng Filter (`JwtFilter`):**
   - Mỗi request tới các API học tập (`/api/elearning/study/**`) đi qua `JwtFilter`.
   - `JwtFilter` lấy Access Token từ Header `Authorization: Bearer <token>`, kiểm tra chữ ký và thời hạn của token.
   - Nếu Access Token hợp lệ, Filter trích xuất claim `refreshToken` trong Access Token đó ra.
   - Thực hiện truy vấn vào database (bảng `student_token`) bằng chuỗi Refresh Token vừa lấy được.
   - Nếu bản ghi trong database có cờ `is_revoked = true` hoặc không tồn tại, Filter sẽ coi như phiên làm việc này đã bị thu hồi (đăng xuất) và trả về ngay mã lỗi **401 Unauthorized** kèm thông báo lỗi Tiếng Việt có dấu, chặn không cho đi vào Controller.

3. **Thu hồi Token khi Đăng xuất:**
   - Khi gọi API `/api/elearning/auth/logout`, hệ thống lấy thông tin sinh viên hiện tại trong Security Context.
   - Sử dụng **Java Stream API** để duyệt qua toàn bộ danh sách các token còn hiệu lực (`is_revoked = false`) của sinh viên này trong database và chuyển cờ `is_revoked = true`.
   - Tiến hành xóa Security Context.
   - Kể từ thời điểm này, bất kỳ request nào dùng lại Access Token cũ (dù thời gian sống 15 phút chưa hết) cũng sẽ bị `JwtFilter` chặn lại vì Refresh Token liên kết trong DB đã chuyển sang trạng thái thu hồi (`is_revoked = true`).

---

## 2. Hướng dẫn chạy thử nghiệm dự án

### Bước 1: Chuẩn bị Cơ sở dữ liệu
- Tạo cơ sở dữ liệu MySQL có tên là `elearning_db`.
- Mở file [application.properties](file:///d:/HN_KS24_CNTT2_IT211_JAVA_WEB_SERVICE/Session20/Session20_Bai4/src/main/resources/application.properties) và điều chỉnh thông tin kết nối (username, password) nếu cần thiết.

### Bước 2: Chạy ứng dụng
- Chạy ứng dụng bằng lệnh Gradle:
  ```bash
  ./gradlew bootRun
  ```
- Ứng dụng sẽ tự động sinh dữ liệu mẫu tại class `DataInitializer` khi cơ sở dữ liệu trống, bao gồm:
  - Tài khoản sinh viên mẫu: `student1@gmail.com` và `student2@gmail.com` (mật khẩu chung: `123456`).
  - Các khóa học mẫu.
  - Thông tin đăng ký học tập (enrollments) mẫu.
  - Một Mock API in chứng chỉ nội bộ tại địa chỉ `/api/mock-certificates` để Feign Client gọi tới mà không cần internet.

### Bước 3: Kiểm thử
- Sử dụng file kịch bản kiểm thử [test-api.http](file:///d:/HN_KS24_CNTT2_IT211_JAVA_WEB_SERVICE/Session20/Session20_Bai4/test-api.http) trực tiếp trên IntelliJ hoặc VS Code Rest Client để chạy các kịch bản test: Đăng nhập, Xem tiến độ, Nhận chứng chỉ thành công, Nhận chứng chỉ thất bại, Đăng xuất, Dùng lại token cũ.
