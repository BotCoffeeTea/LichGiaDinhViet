# CHANGELOG

## [1.0.0] — 2026-12-26 (bản dựng thử nghiệm)
### Mới
- Bộ máy lịch âm Việt Nam UTC+7 1900–2100: chuyển đổi hai chiều, tháng nhuận, Can Chi, 24 tiết khí, giờ hoàng đạo/hắc đạo, ngày lễ.
- Giao diện Compose Material 3 với 5 tab: Lịch, Sự kiện, Nếp Nhà, Giao diện, Cài đặt; chế độ Di sản Việt/Tối giản/Tối.
- Lịch ngày/tuần/tháng; chi tiết ngày đầy đủ.
- Sự kiện âm/dương: thêm/sửa/xóa/tìm/lọc/sắp xếp; lặp ngày/tuần/tháng/năm; chính sách ngày âm không tồn tại; xem trước 3 năm; bỏ một lần lặp.
- Nhắc: AlarmManager chính xác khi có quyền, fallback không chính xác; kênh thông báo; đặt lại sau khởi động/đổi giờ/đổi múi giờ/cập nhật.
- Sổ Nếp Nhà: thành viên, ngày sinh, ngày mất, quan hệ, sổ giỗ, đếm ngược, gia phả danh sách; xóa thành viên hỏi cách xử lý sự kiện.
- Widget Glance 2×2, 2×4, 4×4; tờ lịch hình nền Canvas.
- Sao lưu/khôi phục `.lgvbackup` có kiểm tra và bản sao an toàn.
- Thư viện văn hóa Việt địa phương; màn hình quyền riêng tư.
- 6 workflow GitHub Actions.

### Đã kiểm chứng
- 14 unit test bộ máy lịch + 9 unit test lặp sự kiện/sao lưu: PASSED.
- Build APK debug: thành công.

### Chưa có / đã biết
- Chưa kiểm thử thiết bị thật, widget, thông báo, sao lưu trên máy.
- Chưa mã hóa sao lưu bằng mật khẩu; chưa có Splash/Onboarding; chưa có Compose UI test.
- Dữ liệu tham chiếu lịch âm chưa phủ 1900–1944, 1946–1949, 2051–2100.
