# DEVICE TESTING GUIDE (Xiaomi / Redmi / POCO, Android 13)

Bạn không cần máy tính hay Android Studio. Làm theo các bước sau.

## 1. Lấy APK
1. Vào GitHub → repository `BotCoffeeTea/LichGiaDinhViet` → tab **Actions**.
2. Mở lần chạy **Android CI** mới nhất (nhánh `Main` hoặc nhánh feature đã tạo Pull Request).
3. Tải artifact **`LichGiaDinhViet-debug-apk`** (chứa `app-debug.apk`).

## 2. Cài đặt
1. Mở tệp APK trên điện thoại → **Cài đặt**. Nếu MIUI cảnh báo, bật **Cho phép cài đặt ứng dụng không rõ nguồn gốc** cho trình duyệt/Tệp.
2. Mở ứng dụng **Lịch Gia Đình Việt**.

## 3. Danh sách kiểm tra
| # | Việc làm | Điều nên thấy |
|---|---|---|
| 1 | Mở app lần đầu | Tab Lịch hiện lưới tháng, hôm nay được tô nổi bật |
| 2 | Đối chiếu ngày âm hôm nay với lịch âm đã biết | Ngày âm khớp |
| 3 | Chuyển Ngày / Tuần / Tháng | Nội dung thay đổi, không crash |
| 4 | Mở Chi tiết ngày | Có Can Chi, tiết khí, giờ hoàng đạo, ngày lễ |
| 5 | Thêm sự kiện âm lịch lặp hàng năm (ví dụ 15/8) | Xem trước hiện các năm tới; thẻ sự kiện có “Kế tiếp” |
| 6 | Sửa sự kiện, bấm “Bỏ lần này” | Lần đó biến mất, các năm khác còn nguyên |
| 7 | Xóa sự kiện | Có hộp thoại xác nhận |
| 8 | Nếp Nhà → Thêm thành viên có ngày mất âm lịch | Hồ sơ hiện ngày giỗ sắp tới và số ngày còn lại |
| 9 | Sổ giỗ | Danh sách giỗ sắp tới đúng thứ tự |
| 10 | Xóa thành viên đang có sự kiện | Hộp thoại cho chọn “Giữ sự kiện, chỉ bỏ liên kết” hoặc “Xóa cả sự kiện”; sự kiện không mất âm thầm |
| 11 | Giao diện → chọn mẫu, màu, minh họa → Lưu ảnh | Ảnh xuất hiện trong Thư viện ảnh → Pictures/LichGiaDinhViet |
| 12 | Đặt hình nền | Màn hình chính dùng hình nền tờ lịch |
| 13 | Thêm widget 2×2, 2×4, 4×4 | Hiện đúng nội dung; kéo giãn được |
| 14 | Cài đặt → Cấp quyền thông báo → Tính lại lịch nhắc | Báo số nhắc đã lên lịch |
| 15 | Tạo sự kiện nhắc sau 2–3 phút (đúng ngày, giờ hiện tại + vài phút) | Thông báo bắn (có thể trễ nếu chưa bật quyền báo thức chính xác) |
| 16 | Khởi động lại máy | Nhắc vẫn còn (mở ứng dụng kiểm tra “Tính lại lịch nhắc”) |
| 17 | Sao lưu → Xuất tệp, rồi Khôi phục từ tệp đó | Báo số sự kiện/thành viên khôi phục; dữ liệu giữ nguyên |
| 18 | Khôi phục từ một tệp không phải sao lưu | Báo “Không khôi phục”, dữ liệu hiện tại không đổi |
| 19 | Bật chế độ máy bay, dùng toàn bộ chức năng | Mọi thứ vẫn hoạt động (ứng dụng không có quyền Internet) |
| 20 | Cài đặt → Quyền riêng tư | Đọc được nội dung chính sách |

## 4. Nếu bạn tắt quyền báo thức chính xác
Cài đặt → mở “Quyền báo thức chính xác”. Trên Xiaomi, bật thêm **Tự khởi động** và đặt pin **Không hạn chế** cho ứng dụng (Cài đặt máy → Ứng dụng → Lịch Gia Đình Việt).

## 5. Báo lỗi
Ghi rõ: bước số trong bảng, điều bạn thấy, điều mong đợi, tên máy và phiên bản Android, ảnh chụp màn hình nếu được. Không gửi kèm tệp sao lưu chứa thông tin gia đình thật.

## 6. Phân biệt với kiểm thử tự động
Unit test JVM chỉ chứng minh logic lịch/sự kiện đúng trên máy tính. Thông báo, widget, hình nền, sao lưu, giao diện **chỉ được xác nhận khi bạn chạy các bước trên điện thoại thật**.
