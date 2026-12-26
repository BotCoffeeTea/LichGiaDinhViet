# PROJECT OVERVIEW — Lịch Gia Đình Việt

## Mục tiêu
Ứng dụng lịch gia đình Việt Nam trên Android, miễn phí, không quảng cáo, offline-first, dữ liệu cục bộ, bản sắc văn hóa Việt (giấy ngà, nâu đất, đỏ son, xanh rêu, vàng lúa).

## Nguyên tắc bất di bất dịch
1. Miễn phí mọi tính năng; không Premium, không thuê bao, không mua trong ứng dụng.
2. Không quảng cáo, không SDK theo dõi/analytics.
3. Không cần tài khoản; không tải dữ liệu gia đình lên máy chủ.
4. Offline-first — không xin quyền `INTERNET`.
5. Không xóa dữ liệu người dùng; sao lưu/khôi phục an toàn.
6. Không tuyên bố điều chưa kiểm chứng (lịch âm, giờ hoàng đạo, nhắc trên thiết bị thật).

## Phạm vi v1.0
| Mã | Phân hệ | Nội dung |
|---|---|---|
| CAL | Lịch Việt | Âm/dương, ngày/tuần/tháng, Can Chi, tiết khí, giờ hoàng đạo/hắc đạo, ngày lễ, mùng 1, Rằm |
| EVT | Sự kiện | Thêm/sửa/xóa/tìm/lọc/sắp xếp; âm & dương; lặp ngày/tuần/tháng/năm; chính sách ngày âm không tồn tại; ngoại lệ từng lần; nhắc trước 0/1/3/7 ngày + giờ |
| FAM | Sổ Nếp Nhà | Thành viên, quan hệ (bảng riêng), ngày sinh, ngày mất, sổ giỗ, đếm ngược, gia phả dạng danh sách |
| WID | Widget | Glance 2×2, 2×4, 4×4, co giãn, chủ đề, bật/tắt nội dung |
| WAL | Hình nền | “Tờ Lịch Của Tôi”: mẫu, màu, minh họa, bật/tắt nội dung, lưu ảnh, đặt hình nền |
| SYS | Hệ thống | Cài đặt, 3 chế độ giao diện, quyền riêng tư, sao lưu/khôi phục JSON có kiểm tra |

Ngoài phạm vi v1.0 (chưa làm): đồng bộ gia đình, nhóm chia sẻ, QR sự kiện, iOS, mã hóa tệp sao lưu bằng mật khẩu, tự đổi hình nền theo ngày.

## Nền tảng
Android native Kotlin, Compose, Material 3, Room, DataStore, Hilt, Glance, AlarmManager + WorkManager, CI GitHub Actions. Chi tiết: `TECHNICAL_SPECIFICATION.md`, `ARCHITECTURE.md`.
