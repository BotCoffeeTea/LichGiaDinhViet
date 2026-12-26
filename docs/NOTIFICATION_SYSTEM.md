# NOTIFICATION SYSTEM

Tệp: `app/src/main/java/vn/lichgiadinhviet/app/reminder/ReminderScheduler.kt`, `LichGiaDinhVietApp.kt`, `MainActivity.kt`.

## Kênh thông báo
- Channel `event_reminders` — tên “Nhắc sự kiện”, IMPORTANCE_HIGH, tạo trong `Application.onCreate`.

## Quy trình
1. Sự kiện có `ReminderEntity` (offsetDays 0/1/3/7…, hour, minute).
2. `ReminderScheduler.rescheduleAll()` đọc toàn bộ sự kiện từ Room.
3. Với mỗi sự kiện: tìm lần kế tiếp bằng `RecurrenceCalculator.nextOccurrence` (tính lại ngày âm theo từng năm), tính thời điểm = ngày xuất hiện − offsetDays lúc hour:minute (múi giờ hệ thống).
4. Hủy nhắc cũ của sự kiện, đặt `AlarmManager.setExactAndAllowWhileIdle` nếu có quyền chính xác; nếu không, dùng `setAndAllowWhileIdle` (có thể trễ) — UI nói rõ điều này.
5. Sự kiện lặp: đặt thêm một lần kế tiếp nữa để nhắc vẫn còn nếu người dùng không mở app.
6. Khi nhắc bắn: `ReminderReceiver` hiển thị thông báo (nếu quyền POST_NOTIFICATIONS được cấp) rồi gọi lại `rescheduleAll()` để lên lịch vòng sau.
7. Gọi lại `rescheduleAll()` khi: mở app, lưu/xóa sự kiện, thêm/xóa ngoại lệ, xóa thành viên, `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, `TIMEZONE_CHANGED`. Nút “Tính lại lịch nhắc” trong Cài đặt.

## Quyền & trạng thái
- `ReminderScheduler.permissionState()`: GRANTED, NOTIFICATION_DENIED, CHANNEL_DISABLED, EXACT_ALARM_DENIED.
- Cài đặt có nút xin quyền thông báo (Android 13+), nút mở cài đặt báo thức chính xác (Android 12+), hướng dẫn Xiaomi/Redmi/POCO (Tự khởi động, pin Không hạn chế). Không ép tắt tối ưu pin.

## Giới hạn chưa kiểm chứng
Chưa chạy trên thiết bị thật. Độ tin cậy nhắc đúng giờ phụ thuộc Android/Xiaomi (chính sách pin, quyền báo thức chính xác, launcher). Không có WorkManager fallback định kỳ; khi quyền thông báo bị từ chối, `ReminderReceiver` im lặng không báo thành công giả.
