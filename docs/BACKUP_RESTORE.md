# BACKUP & RESTORE

Tệp: `app/src/main/java/vn/lichgiadinhviet/app/data/repository/BackupRepository.kt`, UI `BackupScreen` trong `ui/screens/SettingsScreens.kt`.

## Định dạng
- Tên tệp gợi ý: `LichGiaDinhViet_Backup_YYYYMMDD.lgvbackup`
- Nội dung: JSON UTF-8 một tệp, gồm `format = "LGV_BACKUP"`, `schemaVersion = 1`, `exportedAt`, `appVersion`, và các mảng: `events`, `categories`, `members`, `relationships`, `reminders`, `exceptions`, `notes`, `widgetConfigs`.
- Xuất qua Storage Access Framework (`CreateDocument`), không cần quyền bộ nhớ.

## Nhập an toàn
1. Đọc tệp, parse JSON; lỗi → `Invalid`, dữ liệu hiện tại giữ nguyên.
2. Kiểm tra `format`, `schemaVersion ≤ 1`.
3. Kiểm tra toàn vẹn: ngày/tháng sự kiện hợp lệ; nhắc thuộc sự kiện tồn tại; quan hệ thuộc thành viên tồn tại; nhóm sự kiện tồn tại.
4. Tạo bản sao an toàn dữ liệu hiện tại trong `filesDir/TruocKhiKhoiPhuc_YYYYMMDD.lgvbackup` (hiển thị đường dẫn).
5. Thay dữ liệu trong một transaction Room.
6. Sau khôi phục, người dùng nên mở Cài đặt → “Tính lại lịch nhắc” để đặt lại alarm (hiện chưa tự động sau khi khôi phục).

## Chưa làm
- Chưa mã hóa tệp bằng mật khẩu (đặc tả ghi “tùy chọn”).
- Chưa đưa ảnh thành viên vào tệp sao lưu (vì chưa có ảnh thành viên).
- Chưa kiểm thử trên thiết bị thật (SAF chọn tệp, khôi phục với dữ liệu lớn).
