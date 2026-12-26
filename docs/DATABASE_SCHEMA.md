# DATABASE SCHEMA (Room, version 1)

Tệp: `app/src/main/java/vn/lichgiadinhviet/app/data/local/Entities.kt`, `Daos.kt`, `AppDatabase.kt`.
UUID (String) cho ID. Thời điểm tạo/cập nhật: UTC epoch milliseconds. Ngày dương trong sự kiện lưu dạng day/month/year; ngày nhuận âm lưu cờ riêng; sự kiện âm lưu ngày âm gốc, không lưu ngày dương đã quy đổi.

| Bảng | Cột chính | Khóa ngoại / Chỉ mục |
|---|---|---|
| `events` | id PK, title, categoryId, calendarType (SOLAR/LUNAR), day, month, year?, isLeapMonth, recurrence (NONE/DAILY/WEEKLY/MONTHLY/YEARLY), invalidDatePolicy, notes, memberId?, imagePath?, createdAt, updatedAt | index categoryId, memberId (không FK cascade để không mất dữ liệu khi xóa nhóm/thành viên) |
| `event_categories` | id PK, name, icon, color, isDefault | 7 nhóm mặc định: cat_gio, cat_sinhnhat, cat_cuoi, cat_embe, cat_kyniem, cat_le, cat_nhac, cat_khac |
| `family_members` | id PK, fullName, nickname, avatarPath?, gender?, note, birthCalendarType?, birthDay?, birthMonth?, birthYear?, birthIsLeap, deathCalendarType?, deathDay?, deathMonth?, deathYear?, deathIsLeap, createdAt, updatedAt | — |
| `family_relationships` | id PK, memberAId, memberBId, relationshipType, createdAt | FK → family_members ON DELETE CASCADE; index memberAId, memberBId |
| `event_members` | eventId, memberId (PK kép) | FK events + family_members ON DELETE CASCADE |
| `reminders` | id PK, eventId, offsetDays, hour, minute | FK events ON DELETE CASCADE; index eventId |
| `event_exceptions` | id PK, eventId, originalEpochDay, action (SKIP/OVERRIDE), overrideTitle?, overrideEpochDay?, note | FK events ON DELETE CASCADE; index eventId |
| `widget_configs` | widgetId PK, theme, layout, showLunar, showHoangDao, showEvents, background | — (bảng sẵn sàng; cấu hình hiện lưu DataStore) |
| `personal_notes` | id PK, date (yyyy-MM-dd), content, updatedAt | — |
| `app_content` | id PK, contentType, content, version | — |

## Quy tắc
- Xóa thành viên: `FamilyRepository.deleteMember(memberId, deleteLinkedEvents)` chạy trong transaction; mặc định chỉ bỏ liên kết (`events.memberId = NULL`), chỉ xóa sự kiện khi người dùng chọn rõ. Quan hệ và event_members của thành viên bị xóa theo CASCADE.
- Xóa sự kiện: nhắc và ngoại lệ CASCADE theo sự kiện.
- Migration: `AppDatabase.MIGRATIONS` (mảng rỗng ở version 1). Khi đổi lược đồ phải thêm `Migration(n, n+1)`; không dùng destructive migration. Schema xuất ra `app/schemas/`.
- Sao lưu/khôi phục: xem `BACKUP_RESTORE.md`.
