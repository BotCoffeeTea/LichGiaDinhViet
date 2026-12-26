# LỊCH GIA ĐÌNH VIỆT

**Vietnamese Family Calendar** — *Lịch Việt – Nếp nhà – Tình thân*

Ứng dụng lịch Android tiếng Việt cho cá nhân và gia đình: âm lịch Việt Nam, giờ hoàng đạo, tiết khí, ngày lễ, sự kiện lặp theo âm lịch, Sổ Nếp Nhà (thành viên, quan hệ, sổ giỗ), widget, tờ lịch hình nền và sao lưu cục bộ.

- **Miễn phí toàn bộ** — không quảng cáo, không Premium, không mua trong ứng dụng.
- **Không cần tài khoản** — không đăng nhập, không máy chủ.
- **Offline-first** — không xin quyền Internet.
- **Dữ liệu ở lại trên máy** — không bán, không tải dữ liệu gia đình lên đâu.

## Công nghệ

Kotlin · Jetpack Compose · Material 3 · Room · DataStore · Hilt · Navigation Compose · Coroutines/Flow · WorkManager · AlarmManager · Jetpack Glance · kotlinx.serialization · JUnit · Gradle Kotlin DSL · GitHub Actions.

- Application ID: `vn.lichgiadinhviet.app`
- Min SDK 26 (Android 8.0), compile/target SDK 35
- Module: `:app` (Android) và `:core:calendar-engine` (Kotlin JVM thuần, không phụ thuộc Android)

## Cấu trúc

```text
app/                        Ứng dụng Android (UI, Room, repository, nhắc nhở, widget, hình nền)
core/calendar-engine/       Bộ máy lịch âm Việt Nam + bộ dữ liệu kiểm chứng
docs/                       Tài liệu kỹ thuật và báo cáo tiến độ
.github/workflows/          CI, unit test, UI test, release thủ công, chất lượng mã
```

## Build và kiểm thử

Yêu cầu: JDK 17, Android SDK (platform 35, build-tools 35).

```bash
./gradlew :core:calendar-engine:test      # kiểm thử bộ máy lịch (bắt buộc)
./gradlew test                            # toàn bộ unit test
./gradlew :app:assembleDebug              # tạo APK debug
./gradlew :app:lintDebug                  # Android Lint
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions:
- `android-ci.yml` — test, lint, build APK debug, lưu artifact `LichGiaDinhViet-debug-apk` và báo cáo test/lint.
- `android-unit-tests.yml` — unit test riêng.
- `android-ui-tests.yml` — Compose UI test trên emulator (chạy thủ công hoặc khi đổi mã UI).
- `android-release.yml` — chạy thủ công; chỉ ký release khi có đủ secrets (`ANDROID_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`). Không tự động phát hành.
- `code-quality.yml` — chặn SDK quảng cáo/theo dõi và quyền Internet.
- `dependency-review.yml` — rà soát thay đổi phụ thuộc.

## Tài liệu

Bắt đầu ở [docs/PROJECT_OVERVIEW.md](docs/PROJECT_OVERVIEW.md) và [docs/PROGRESS_REPORT.md](docs/PROGRESS_REPORT.md) để biết chính xác phần nào đã xong, phần nào chưa.

## Pháp lý thuật toán

Bộ máy lịch dùng công thức thiên văn của Jean Meeus (*Astronomical Algorithms*, 1998) theo cách trình bày trong mã tham chiếu “amlich” của Hồ Ngọc Đức (2006, cho phép dùng kèm ghi công). Toàn bộ mã Kotlin là mã mới của dự án. Giấy phép thư viện bên thứ ba theo giấy phép gốc của chúng (Apache 2.0, v.v.).
