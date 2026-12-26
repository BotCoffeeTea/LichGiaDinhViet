# WIDGET SPECIFICATION

Tệp: `app/src/main/java/vn/lichgiadinhviet/app/widget/CalendarWidgets.kt`, metadata `app/src/main/res/xml/widget_*_info.xml`, manifest receiver `Widget2x2Receiver`, `Widget2x4Receiver`, `Widget4x4Receiver`.

## Preset
| Widget | Nội dung | targetCell | min kích thước |
|---|---|---|---|
| `Widget2x2` | Thứ, ngày dương lớn, ngày âm, tháng/năm | 2×2 | 110×110dp |
| `Widget2x4` | Thứ, ngày/tháng dương, ngày âm + Can Chi năm, giờ hoàng đạo, sự kiện hôm nay | 4×2 | 250×110dp |
| `Widget4x4` | Tiêu đề tháng, lưới tháng (đánh dấu hôm nay, ngày lễ ✦, sự kiện •), dòng hôm nay | 4×4 | 250×250dp |

## Tính năng
- `SizeMode.Responsive` với 3 mốc kích thước mỗi widget → co giãn theo kích thước thực tế.
- Chạm → mở `MainActivity`.
- Chủ đề `heritage` (giấy ngà/đỏ son) hoặc `minimal` (trắng/nâu đất) chọn ở tab Giao diện.
- Bật/tắt ngày âm, giờ hoàng đạo, sự kiện ở tab Giao diện (DataStore).
- Dữ liệu đọc cục bộ: engine + Room (`AppDatabase.getInstance`) + DataStore; không dịch vụ nền thường trực, không tải ảnh.
- Cập nhật: `updatePeriodMillis = 86400000` (launcher có thể làm trễ), thêm `updateAll` mỗi lần mở app.
- Khi lỗi đọc dữ liệu: hiện chữ “Lịch Gia Đình Việt” thay vì màn hình trống.

## Chưa làm / chưa kiểm chứng
- Chưa có Activity cấu hình riêng cho từng widget (Spec 10.3 màn hình 17) — cấu hình chung.
- Chưa xem widget trên launcher Xiaomi thật; chưa kiểm tra resize thực tế. Không cam kết giống nhau trên mọi launcher/Android.
