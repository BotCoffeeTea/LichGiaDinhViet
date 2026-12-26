# CALENDAR VALIDATION

## Phương pháp
Bộ dữ liệu tham chiếu đặt trong `core/calendar-engine/src/test/resources/`, mỗi tệp ghi rõ nguồn, URL và ngày thu thập (26/12/2026). Không có dữ liệu tham chiếu giả.

| Tệp | Nội dung | Nguồn |
|---|---|---|
| `lunar-reference-1900-1950.json` | Tết 1945 (13/2), Tết 1950 (17/2) | Wikimedia tiếng Việt (Tết), cv.cm |
| `lunar-reference-1951-2000.json` | Tết 1976–2000 (25 mốc) | cv.cm — bảng Tết 1950–2036 |
| `lunar-reference-2001-2050.json` | Tết 2001–2050 (50 mốc) | cv.cm, amlich.org, lichnhanh.net; chéo kiểm 2012–2030 |
| `lunar-reference-2051-2100.json` | **Trống có chủ ý** — chưa thu thập nguồn độc lập | — |
| `leap-month-cases.json` | 19 tháng nhuận 1985–2033 (đầu/cuối tháng) | lichamviet.com, phamhungtien.com; chéo kiểm 2020–2033 |
| `solar-term-cases.json` | 24 tiết khí năm 2024 | HKO (tên, kinh độ), bảng ngày chuẩn |
| `vietnam-timezone-cases.json` | Tết 1968, 1985, 2007, 2030 (khác Trung Quốc) | cv.cm, tinhtuoi.com, Wikipedia (Tết Mậu Thân) |

## Kết quả kiểm thử tự động
- `ReferenceDataTest` (6 test): Tết theo dữ liệu tham chiếu 76 mốc, tháng nhuận (19 mốc, gồm nhuận 2/2023 và nhuận 11/2033), tiết khí 2024, khác biệt múi giờ Việt Nam, năm không nhuận báo lỗi đúng.
- `EngineBehaviorTest` (8 test): chuyển đổi ngược nhất quán **từng ngày 01/01/1901 → 31/12/2099** (72.684 ngày); độ dài tháng 29/30 khớp ngày đầu tháng kế; ngày cuối năm/đầu năm; 30/1/2024 = 30 tháng Chạp 2023; Trung Thu 2024 = 17/9; Can Chi; bảng giờ hoàng đạo; tiết khí; lỗi đầu vào; ngày ngoài phạm vi.

Tất cả 14 test chạy xanh bằng `./gradlew :core:calendar-engine:test`.

## Phần chưa được kiểm chứng độc lập (trung thực)
1. **Tết 1900–1944 và 1946–1949**: chỉ có xác nhận rằng thuật toán nhất quán nội bộ; chưa có bảng nguồn độc lập trong repo.
2. **Tết 2051–2100**: chưa có dữ liệu tham chiếu. Chuyển đổi ngược nhất quán đạt, nhưng độ chính xác ngày Tết/tháng nhuận chưa chứng minh độc lập.
3. **Bảng giờ hoàng đạo**: hai trang Việt ngữ khớp nhau về giờ; chưa đối chiếu được lịch cổ sơ cấp. Tên thần có dị danh (Thiên Đức/Kim Đường, Nguyên Vũ/Huyền Vũ) nên ứng dụng chỉ hiển thị giờ, không gán tên thần.
4. **Tiết khí 2024**: ngày khớp bảng chuẩn; các năm khác chỉ có kiểm tra cấu trúc (24 tiết, 12 trung khí, đúng thứ tự). Chưa đối chiếu từng năm 1900–2100 với bảng giờ giao tiết bên ngoài.
5. **Thời điểm giao tiết/sóc sát nửa đêm** trong khoảng vài phút: rủi ro lệch ngày; chưa kiểm chứng toàn bộ các ca biên.

Không có kiểm thử thiết bị thật nào được thực hiện trong môi trường này. Không tuyên bố độ chính xác ngoài những gì đã nêu.
