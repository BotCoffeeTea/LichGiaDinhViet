# PRIVACY & SECURITY

## Nguyên tắc
- Không quảng cáo, không SDK theo dõi/analytics (CI `code-quality.yml` chặn các gói phổ biến).
- Không quyền `INTERNET` trong manifest (CI kiểm tra). Ứng dụng không thể tải dữ liệu lên mạng.
- Không tài khoản, không đăng nhập, không máy chủ.
- Dữ liệu gia đình lưu cục bộ trong Room (`lichgiadinhviet.db`) và DataStore (`settings`).
- Không ghi dữ liệu riêng tư ra log; không lưu bí mật trong mã nguồn.
- Android Auto Backup bị cấu hình loại trừ cơ sở dữ liệu (`backup_rules.xml`, `data_extraction_rules.xml`) để sao lưu tệp do người dùng chủ động; sao lưu/khôi phục qua tệp `.lgvbackup`.

## Quyền
| Quyền | Mục đích | Bắt buộc? |
|---|---|---|
| POST_NOTIFICATIONS | Hiện nhắc sự kiện (Android 13+) | Không — từ chối thì không có thông báo |
| RECEIVE_BOOT_COMPLETED | Đặt lại nhắc sau khởi động | Có khai báo, vô hại |
| SCHEDULE_EXACT_ALARM | Nhắc đúng giờ khi Android cho phép | Không — fallback không chính xác |
| SET_WALLPAPER | Đặt hình nền do người dùng tạo | Không |

## Rủi ro còn lại
- Tệp sao lưu chưa mã hóa — người dùng cần tự bảo quản.
- Dữ liệu Room không mã hóa cấp tệp (dựa vào sandbox Android).
- Chưa có kiểm thử bảo mật độc lập hay rà soát CVE tự động ngoài dependency-review.

Chính sách quyền riêng tư hiển thị trong ứng dụng: Cài đặt → Quyền riêng tư.
