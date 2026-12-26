# TESTING STRATEGY

## 5 lớp kiểm thử
1. **Unit test JVM (đã chạy, xanh)**
   - `:core:calendar-engine` — 14 test: chuyển đổi ngược nhất quán từng ngày 01/01/1901–31/12/2099 (72.684 ngày), dữ liệu tham chiếu Tết 1945–2050 (76 mốc), tháng nhuận (19 ca), tiết khí 2024, khác biệt múi giờ Việt Nam, Can Chi, giờ hoàng đạo, lỗi đầu vào, kiểm tra trung thực tệp 2051–2100 rỗng.
   - `:app` — `RecurrenceCalculatorTest` (9 test): lặp âm theo từng năm, tháng nhuận, ngày 30 tháng thiếu với 3 chính sách, ngoại lệ SKIP/OVERRIDE chỉ ảnh hưởng một lần, 29/2, sự kiện một lần + lần kế tiếp, Tết 2024–2030, sổ giỗ (Giỗ Tổ 2024), tuần tự hóa sao lưu.
2. **Integration test** — chưa có test integration riêng với Room in-memory/SAF. Đây là khoảng trống.
3. **Compose UI test** — chưa viết `androidTest`; workflow `android-ui-tests.yml` sẵn sàng nhưng sẽ không có test nào để chạy.
4. **Build/Lint** — `:app:assembleDebug` xanh (APK 20,9 MB). Lint chưa chạy trong môi trường này; CI sẽ chạy `:app:lintDebug`.
5. **Thiết bị thật** — CHƯA thực hiện. Xem `DEVICE_TESTING_GUIDE.md`.

## Lệnh
```bash
./gradlew test                     # toàn bộ unit test
./gradlew :core:calendar-engine:test
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
```

## Quy tắc
Không tạo dữ liệu tham chiếu giả; không đánh dấu đã kiểm chứng thiết bị khi chưa chạy; khi sửa logic phải chạy lại test liên quan.
