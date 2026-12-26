# DEVELOPMENT ROADMAP

| Giai đoạn | Nội dung | Điều kiện hoàn thành | Trạng thái |
|---|---|---|---|
| 0 | Kiểm tra repository, quyền, môi trường | Xác nhận repo `BotCoffeeTea/LichGiaDinhViet`, nhánh `Main`, chỉ có README | COMPLETED |
| 1 | Nền tảng Android, Gradle, CI, Design System | Build APK debug đầu tiên | Hoàn thành phần mã + build cục bộ; CI chờ chạy trên GitHub |
| 2 | Calendar Engine | Thuật toán + bộ test tham chiếu đạt | COMPLETED (14 test xanh; độ phủ tham chiếu ghi trong CALENDAR_VALIDATION) |
| 3 | Giao diện lịch | Ngày/tuần/tháng, chi tiết ngày | Mã xong; chờ kiểm thử thiết bị |
| 4 | Sự kiện | CRUD, âm/dương, lặp, nhắc | Mã xong + 9 unit test; chờ kiểm thử thiết bị |
| 5 | Sổ Nếp Nhà | Thành viên, quan hệ, sổ giỗ, gia phả | Mã xong; chờ kiểm thử thiết bị |
| 6 | Widget & hình nền | 3 preset, tờ lịch | Mã xong; chờ kiểm thử launcher |
| 7 | Sao lưu, văn hóa, quyền riêng tư | Xuất/nhập, thư viện văn hóa, chính sách | Mã xong; chưa mã hóa sao lưu |
| 8 | QA & phát hành | Regression, thiết bị thật, APK/AAB ký | NOT STARTED |

## Việc ưu tiên tiếp theo
1. Chạy CI GitHub Actions, cài APK debug lên Xiaomi/Redmi/POCO và làm theo `DEVICE_TESTING_GUIDE.md`.
2. Bổ sung Compose UI test cơ bản (lịch tháng hiển thị ngày âm, thêm sự kiện).
3. Bổ sung dữ liệu tham chiếu lịch âm 1900–1949 và 2051–2100.
4. Mã hóa sao lưu bằng mật khẩu; Splash/Onboarding; cấu hình widget từng cái.
5. Ký release bằng keystore qua GitHub Secrets.
