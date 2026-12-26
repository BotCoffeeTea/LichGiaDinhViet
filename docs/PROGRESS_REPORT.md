# PROGRESS REPORT

Cập nhật: 26/12/2026

## Trạng thái tổng hợp
| Giai đoạn | Trạng thái |
|---|---|
| 0 — Kiểm tra repository & môi trường | COMPLETED (audit gián tiếp qua API GitHub: repo `BotCoffeeTea/LichGiaDinhViet`, nhánh mặc định `Main`, chỉ có `README.md`) |
| 1 — Nền tảng Android, Gradle, CI, Design System | IN PROGRESS (mã đầy đủ; chờ xác nhận build APK + push) |
| 2 — Calendar Engine | COMPLETED (14 test xanh; phạm vi kiểm chứng ghi rõ trong CALENDAR_VALIDATION) |
| 3 — Giao diện lịch | IN PROGRESS (ngày/tuần/tháng, chi tiết ngày đã có mã; chưa test thiết bị) |
| 4 — Sự kiện | IN PROGRESS (CRUD, âm/dương, lặp, ngoại lệ, nhắc đã có mã; chưa test thiết bị) |
| 5 — Sổ Nếp Nhà | IN PROGRESS (thành viên, quan hệ, sổ giỗ, gia phả danh sách đã có mã; chưa test thiết bị) |
| 6 — Widget & hình nền | IN PROGRESS (3 preset Glance, tờ lịch Canvas đã có mã; chưa xem trên launcher) |
| 7 — Sao lưu, văn hóa, quyền riêng tư | IN PROGRESS (xuất/khôi phục JSON có kiểm tra + bản sao an toàn; chưa có mã hóa mật khẩu) |
| 8 — QA & phát hành | NOT STARTED (chưa test thiết bị thật, chưa ký release) |

## Đã làm
- Tạo project Gradle Kotlin DSL: `:app`, `:core:calendar-engine`; version catalog tập trung.
- Bộ máy lịch âm Việt Nam đầy đủ (chuyển đổi 2 chiều, tháng nhuận, Can Chi, tiết khí, giờ hoàng đạo/hắc đạo, ngày lễ) + 14 unit test + 7 tệp dữ liệu tham chiếu có nguồn.
- Room 10 bảng (UUID, khóa ngoại, chỉ mục, migration registry, không destructive migration).
- UI Compose Material 3: 5 tab (Lịch, Sự kiện, Nếp Nhà, Giao diện, Cài đặt) + màn hình chi tiết ngày, sửa sự kiện, thành viên, sổ giỗ, gia phả, văn hóa, sao lưu, riêng tư.
- 3 chế độ giao diện (Di sản Việt, Tối giản, Tối); bảng màu chính thức.
- Nhắc: AlarmManager chính xác khi có quyền, fallback không chính xác, kênh thông báo, phục hồi sau khởi động/đổi giờ/đổi múi giờ/cập nhật app.
- Widget Glance 2×2, 2×4, 4×4 có chủ đề và bật/tắt nội dung.
- Tạo hình nền 1080×2400 bằng Canvas, lưu vào Pictures/LichGiaDinhViet, đặt hình nền.
- Sao lưu/khôi phục `.lgvbackup` (JSON) có kiểm tra định dạng, phiên bản, toàn vẹn tham chiếu; tạo bản sao an toàn trước khi khôi phục.
- 6 workflow GitHub Actions.

## Kiểm thử đã chạy
- `./gradlew :core:calendar-engine:test` — 14/14 PASSED (môi trường cục bộ JDK 17 + Gradle 8.11.1).
- Build APK debug: xem kết quả trong báo cáo cuối cùng của phiên làm việc.
- Không chạy test thiết bị thật. Không chạy Compose UI test trên emulator.

## Vấn đề đã biết / còn thiếu
- Chưa có Splash Screen, Onboarding riêng.
- Chưa có mã hóa tệp sao lưu bằng mật khẩu; chưa đóng gói ảnh thành viên/ảnh minh họa.
- Chưa có ngoại lệ “đổi ngày/đổi tên một lần lặp” trên UI (mới có nút “Bỏ lần này” tạo SKIP; lớp dữ liệu đã hỗ trợ OVERRIDE).
- Chưa kiểm chứng lịch âm độc lập cho 1900–1944, 1946–1949 và 2051–2100.
- Chưa test thông báo, widget, sao lưu, hình nền trên thiết bị Xiaomi/Redmi/POCO thật.
- Chưa tạo Gradle wrapper đã commit (CI tự fallback `gradle` nếu thiếu `./gradlew`).

## Việc tiếp theo
1. Chạy kiểm thử thiết bị thật theo `DEVICE_TESTING_GUIDE.md`.
2. Bổ sung dữ liệu tham chiếu cho các giai đoạn còn thiếu.
3. Mã hóa sao lưu bằng mật khẩu; màn hình Onboarding.
4. Ký release khi có keystore.
