# StudyFlow – Nhóm 16

Ứng dụng quản lý công việc học tập trên Android, gồm giao diện sinh viên và Admin trong cùng một ứng dụng.

## 1. Môi trường

- Android Studio, JDK 17, Android SDK 35; thiết bị Android API 26 trở lên.
- Gradle 8.11.1 (theo cấu hình Wrapper), Kotlin, Jetpack Compose, Material 3.
- SQL Server 2017 trở lên (theo tập lệnh SQL), SSMS; kết nối JDBC jTDS 1.3.1.
- Internet để tải các dependency khi đồng bộ Gradle.

## 2. Cài đặt cơ sở dữ liệu

1. Mở SSMS và kết nối Database Engine bằng tài khoản quản trị.
2. Mở `Nhom16_UngDungQLCV.sql` và Execute nếu database chưa tồn tại. Không chạy lại toàn bộ trên database đang sử dụng. File đã chứa cột `TienDo`, không cần script nâng cấp riêng.
3. Mở SQL Server Configuration Manager (SQL Server 2025: Win+R, nhập `SQLServerManager17.msc`). Bật TCP/IP cho instance đang sử dụng. Nếu Listen All = Yes, tại IPAll xóa TCP Dynamic Ports và đặt TCP Port = 1433. Khởi động lại dịch vụ SQL Server.
4. Bật SQL Server and Windows Authentication mode trong Server Properties > Security nếu cần; khởi động lại dịch vụ sau khi thay đổi.
5. Tạo tài khoản SQL riêng cho thử nghiệm. Thay mật khẩu mẫu bằng mật khẩu mạnh riêng trước khi chạy đoạn sau một lần:

```sql
USE master;
GO
CREATE LOGIN studyflow_app WITH PASSWORD = 'REPLACE_WITH_STRONG_PASSWORD';
GO
USE Nhom16_UngDungQLCV;
GO
CREATE USER studyflow_app FOR LOGIN studyflow_app;
GRANT SELECT ON dbo.MonHoc TO studyflow_app;
GRANT SELECT ON dbo.LopHocPhan TO studyflow_app;
GRANT SELECT ON dbo.GiangVien TO studyflow_app;
GRANT SELECT, INSERT ON dbo.DangKyHoc TO studyflow_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON dbo.CongViec TO studyflow_app;
GO
```

Không sử dụng tài khoản sa hoặc cấp db_owner cho ứng dụng. Chỉ thử nghiệm với dữ liệu demo trong môi trường cô lập; không mở cổng SQL ra Internet.

Kiểm tra cổng bằng PowerShell:

```powershell
Test-NetConnection 127.0.0.1 -Port 1433
```

Kết quả cần là `TcpTestSucceeded : True`. Kiểm tra đăng nhập SQL Authentication trong SSMS với server `127.0.0.1,1433`.

## 3. Chạy ứng dụng

1. Giải nén ZIP, mở thư mục chứa `settings.gradle.kts` trong Android Studio.
2. Chọn Gradle JDK 17, cài SDK 35, thực hiện Gradle Sync.
3. Chọn Android Emulator hoặc thiết bị thật và Run.
4. Chọn Sinh viên tại màn hình đăng nhập. Nhập máy chủ:cổng `10.0.2.2:1433` (Android Emulator chuẩn), tài khoản SQL và mật khẩu đã tạo. Với thiết bị thật, dùng địa chỉ máy chủ có thể truy cập từ thiết bị và cấu hình mạng/firewall phù hợp.
5. Chọn Admin để sử dụng giao diện quản trị cục bộ. Bản này chưa xác thực email/mật khẩu ứng dụng qua SQL Server.

Không cần chạy Web API hoặc Backend riêng. JDBC yêu cầu kết nối SSL (`ssl=require`); khả năng tương thích jTDS với Android và TLS của SQL Server 2025 cần kiểm thử thực tế.

## 4. Chức năng và dữ liệu

- Sinh viên: quản lý môn học, công việc, deadline, tìm kiếm/lọc, tiến độ, thống kê, lịch, đánh giá và cài đặt.
- Admin: giao diện quản lý người dùng, thông báo và cài đặt.
- JDBC: đọc môn đã đăng ký và công việc của tài khoản demo ID 1; thêm đăng ký, thêm/sửa/xóa công việc, cập nhật tiến độ. Chưa hỗ trợ sửa/xóa đăng ký hiện có. Có kiểm tra xung đột dữ liệu và transaction.
- Admin, hồ sơ, đánh giá và các dữ liệu ngoài phạm vi JDBC vẫn lưu cục bộ.
- Widget: nhấn giữ khoảng trống màn hình chính Android > Widgets > tìm ứng dụng Nhóm 16 - Quản lý học tập > kéo Widget ra màn hình. Bản ZIP này sử dụng Widget danh sách cơ bản, đọc dữ liệu cục bộ.

## 5. Build AAB

Android Studio > Build > Generate Signed Bundle / APK > Android App Bundle > chọn hoặc tạo keystore > release > Create/Finish. Kiểm tra thư mục đầu ra được Android Studio thông báo (thường là `app/release/` hoặc `app/build/outputs/bundle/release/`). Không đưa keystore hoặc mật khẩu lên GitHub. Có thể chạy `gradlew.bat bundleRelease` trên Windows để build, nhưng bản Gradle hiện chưa cấu hình ký release.

## 6. Xử lý lỗi

| Lỗi | Kiểm tra |
|---|---|
| Network error / timeout | Dịch vụ SQL, TCP/IP, cổng, địa chỉ máy chủ, firewall |
| Login failed | SQL Authentication, login, mật khẩu và quyền |
| Invalid column name TienDo | Schema SQL chưa được cập nhật |
| SSL / handshake | Tương thích TLS và driver jTDS; không tắt bảo mật để triển khai thực tế |
| Dữ liệu đã thay đổi | Tải lại dữ liệu trước khi thử lưu, tránh ghi đè thay đổi khác |
| Gradle Sync lỗi | JDK, SDK, mạng và dependency |

## 7. Phạm vi kiểm thử

Mã nguồn và SQL là bản phục vụ học tập. Chưa xác nhận build release, kết nối JDBC trên SQL Server 2025 hoặc toàn bộ nghiệp vụ trong môi trường thực tế. Không dùng tài khoản demo chung cho hệ thống sản xuất.
