# RELEASE GUIDE

## Điều kiện phát hành (theo đặc tả)
- Toàn bộ unit test xanh (`./gradlew test`).
- Lịch âm được kiểm chứng (đã có cho 1945–2050 và tháng nhuận 1985–2033; chưa đủ cho 1900–1944, 2051–2100).
- Kiểm thử thiết bị thật đã ghi kết quả (hiện CHƯA có).
- Widget, thông báo, sao lưu đã kiểm thử trên thiết bị thật (hiện CHƯA có).
- Changelog cập nhật (`docs/CHANGELOG.md`).

**Kết luận trung thực:** bản v1.0 hiện đạt mức **debug APK dùng thử**, chưa đủ điều kiện phát hành chính thức vì chưa có kiểm thử thiết bị thật và phạm vi kiểm chứng lịch còn khoảng trống.

## Tạo debug APK
```bash
./gradlew :app:assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```
Trên GitHub: chạy `Android CI` → tải artifact `LichGiaDinhViet-debug-apk`.

## Ký release (thủ công)
1. Tạo keystore (làm ở máy bạn, KHÔNG commit keystore):
   `keytool -genkeypair -v -keystore release.keystore -alias lgdv -keyalg RSA -keysize 2048 -validity 10000`
2. Thêm GitHub Secrets: `ANDROID_KEYSTORE_BASE64` (base64 của keystore), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
3. Actions → **Android Release (manual, signed only when secrets exist)** → Run workflow → chọn `build_release = true`.
4. Workflow chạy test, build debug APK, rồi khi có đủ secrets mới chèn cấu hình ký và build `assembleRelease` + `bundleRelease`, tải lên artifact `LichGiaDinhViet-release`.
5. Không tự động phát hành lên Google Play; không push tag tự động.

## Ghi chú
- Chưa có proguard rules tùy chỉnh; `isMinifyEnabled = false` ở release để tránh lỗi chưa kiểm chứng.
- Trước khi phát hành: chạy `lintDebug`, cập nhật `CHANGELOG.md`, kiểm tra `docs/DEVICE_TESTING_GUIDE.md` đã có bằng chứng trên thiết bị.
