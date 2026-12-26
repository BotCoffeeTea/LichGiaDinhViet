# ARCHITECTURE

## Tổng thể

```text
:core:calendar-engine        Kotlin JVM thuần — không phụ thuộc Android/Compose
  Astronomy                  newMoon (Meeus ch.49), sunLongitude (Meeus ch.25)
  VietnameseCalendarEngine   interface + VietnameseCalendarEngineImpl (UTC+7)
  CanChiRules, HoangDaoRules, SolarTermNames, VietnameseHolidays
  Models                     LunarDate, SolarDateResult, CanChiInfo, SolarTermInfo, HoangDaoHour, LunarMonthInfo

:app                         Android app (một module để giữ ranh giới bằng package)
  data/local                 Room: Entities, DAOs, AppDatabase (10 entity)
  data/repository            EventRepository, FamilyRepository, SettingsRepository, BackupRepository
  domain                     RecurrenceCalculator, MemorialCalculator (thuần Kotlin, test được)
  reminder                   ReminderScheduler, ReminderReceiver, BootReceiver
  widget                     Glance: Widget2x2, Widget2x4, Widget4x4 + Receiver
  ui/presentation            CalendarPresenter (dựng ô lịch, thông tin ngày)
  ui/theme                   HeritageColors, Typography, Spacing, ThemeMode
  ui/components              SectionCard, InfoRow, Tag, EmptyState
  ui/screens                 Calendar, DayDetail, Events, EventEdit, Family, MemberEdit, MemberDetail, Memorial, Tree, Appearance(+Wallpaper), Culture, Settings, Backup, Privacy
  ui/wallpaper               WallpaperRenderer (vẽ Bitmap bằng Canvas)
  di/AppModule               Hilt cung cấp engine, database, settings
  MainActivity               NavHost + bottom navigation 5 tab
```

## Luồng dữ liệu
- UI (Compose) → `AppViewModel` (Hilt) → Repository → Room/DataStore. Composable không truy vấn DB và không tự tính lịch; phép tính đặt trong engine hoặc `CalendarPresenter`/`RecurrenceCalculator`.
- Thay đổi sự kiện/nhắc → `EventRepository.save` → `ReminderScheduler.rescheduleAll()` (tính lần kế tiếp bằng engine, đặt AlarmManager).
- Khởi động lại máy / đổi giờ / cập nhật app → `BootReceiver` → `rescheduleAll()`.
- Mở app → reschedule nhắc + cập nhật 3 widget.
- Room là nguồn sự thật duy nhất; widget đọc trực tiếp Room qua `AppDatabase.getInstance`.

## Quyết định kiến trúc
1. Tách ít module Gradle (app + calendar-engine) nhưng giữ ranh giới package rõ ràng — Spec 3.3 cho phép. Engine tách module thật để test độc lập không cần Android SDK.
2. Đa số logic nghiệp vụ thuần Kotlin (`RecurrenceCalculator`, `MemorialCalculator`, `CalendarPresenter`) để test JVM nhanh.
3. Widget dùng `Room` trực tiếp + `SettingsRepository` qua DataStore; không chạy dịch vụ nền thường trực.
4. Không có DI trong widget receiver; dùng singleton `AppDatabase.getInstance`.
5. Hình nền sinh bằng Canvas từ mã, không nhúng ảnh lớn, không tải Internet.

## Giới hạn đã biết
- Không có WorkManager worker định kỳ; làm mới chủ yếu khi mở app/widget refresh của launcher và khi nhắc bắn.
- Chưa có màn hình Màn hình chờ (Splash) và Onboarding riêng (Spec 10.3 liệt kê; chưa làm).
- Chưa có mã hóa tệp sao lưu bằng mật khẩu.
- Chưa có ảnh minh họa PNG/WebP đóng gói; minh họa được vẽ vector bằng Canvas.
