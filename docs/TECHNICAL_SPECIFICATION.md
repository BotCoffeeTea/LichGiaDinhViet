# TECHNICAL SPECIFICATION (bản triển khai thực tế)

Tài liệu này ghi lại đặc tả kỹ thuật v1.0 đã triển khai trong repository. Đặc tả gốc nằm trong yêu cầu sản phẩm; khi có khác biệt, ghi rõ ở mục “Khác biệt”.

## 1. Định danh
- Tên: Lịch Gia Đình Việt (Vietnamese Family Calendar)
- Application ID: `vn.lichgiadinhviet.app`
- Version: 1.0.0 (versionCode 1)
- Min SDK 26, compile/target SDK 35, JDK 17, Gradle 8.11.1, AGP 8.7.3, Kotlin 2.0.21

## 2. Ngôn ngữ & thư viện (phiên bản tập trung ở `gradle/libs.versions.toml`)
Compose BOM 2024.12.01, Material 3, Material Icons Extended, Navigation Compose 2.8.5, Lifecycle 2.8.7, Room 2.6.1 (KSP), DataStore 1.1.1, Hilt 2.52 (KSP), Glance AppWidget 1.1.1, WorkManager 2.10.0, kotlinx.serialization 1.7.3, Coroutines 1.9.0, Coil 2.7.0, JUnit 4.13.2, MockK 1.13.13, AndroidX Test + Compose UI Test. Không có alpha/beta/snapshot.

## 3. Quyền Android
`POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `SCHEDULE_EXACT_ALARM`, `SET_WALLPAPER`. **Không có `INTERNET`**; không danh bạ, vị trí, micro, camera, SMS, cuộc gọi; không quyền đọc bộ nhớ ngoài (ảnh lưu qua MediaStore).

## 4. Bộ máy lịch
Xem `CALENDAR_ALGORITHM.md` và `CALENDAR_VALIDATION.md`. Engine là module JVM thuần `:core:calendar-engine`.

## 5. Cơ sở dữ liệu
Xem `DATABASE_SCHEMA.md`. 10 bảng, UUID String, khóa ngoại, chỉ mục, migration registry rỗng cho v1, không `fallbackToDestructiveMigration`.

## 6. Sự kiện & lặp
Xem `ARCHITECTURE.md` (RecurrenceCalculator). Chính sách ngày âm không tồn tại: `SKIP` (mặc định), `USE_LAST_DAY`, `USE_FIRST_DAY`. Ngoại lệ theo từng lần: `EventExceptionEntity.action = SKIP | OVERRIDE`. UI hiện hỗ trợ tạo SKIP và dữ liệu hỗ trợ OVERRIDE.

## 7. Nhắc nhở
Xem `NOTIFICATION_SYSTEM.md`.

## 8. Widget & hình nền
Xem `WIDGET_SPECIFICATION.md`.

## 9. Sao lưu
Xem `BACKUP_RESTORE.md`. Tệp `.lgvbackup` là JSON UTF-8; phiên bản định dạng 1.

## 10. Khác biệt so với đặc tả gốc (trung thực)
- Chưa có màn hình Splash/Onboarding riêng; ứng dụng mở thẳng vào tab Lịch.
- Chưa có mã hóa tệp sao lưu bằng mật khẩu.
- Chưa có màn hình cấu hình widget riêng theo từng widget; cấu hình chung ở tab Giao diện.
- Chưa có “Nuxt/WorkManager worker” định kỳ làm mới widget/nhắc; dùng AlarmManager + cập nhật khi mở app/widget.
- Không có ảnh chân dung thành viên và ảnh minh họa dạng tệp; cột `avatarPath`, `imagePath` đã có trong lược đồ nhưng chưa có UI chọn ảnh.
- Thư viện văn hóa là nội dung văn bản địa phương; chưa có bản dịch hay duyệt nguồn hàn lâm.
