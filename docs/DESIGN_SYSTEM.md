# DESIGN SYSTEM

Tệp: `app/src/main/java/vn/lichgiadinhviet/app/ui/theme/Theme.kt`, `ui/components/Components.kt`.

## Bảng màu chính thức
| Tên | HEX |
|---|---|
| Giấy ngà | `#E9D7B5` |
| Nâu đất | `#806044` |
| Nâu mực | `#382B20` |
| Đỏ son | `#A83C32` |
| Xanh rêu | `#53634B` |
| Vàng lúa | `#D6B66D` |

## Chế độ giao diện
1. **Di sản Việt (HERITAGE)** — sáng: nền giấy `#F8F1E1`, đỏ son làm primary; nền tối theo hệ thống: nâu mực đậm, chữ ngà.
2. **Tối giản (MINIMAL)** — nền trắng ngà, primary nâu mực, ít trang trí.
3. **Tối (DARK)** — luôn dùng bảng màu tối.

## Typography
- Serif (`FontFamily.Serif`) cho tiêu đề, ngày lớn, tên tháng.
- Sans-serif cho nội dung, nút, nhãn.
- Có `fontFamily = Serif/SansSerif` hỗ trợ dấu tiếng Việt theo font hệ thống Android; ứng dụng không nhúng font riêng để giữ APK gọn. Font scaling theo hệ thống được Compose hỗ trợ mặc định.

## Spacing
`xs=4, sm=8, md=12, lg=16, xl=24` dp.

## Thành phần
`SectionCard` (thẻ nền surface, tiêu đề màu primary), `InfoRow` (nhãn – giá trị), `Tag` (nhãn nhỏ bo góc), `EmptyState` (biểu trưng lúa + lời nhắc). Nút chính `Button`, nút phụ `OutlinedButton`, chọn nhanh `FilterChip`, danh sách `LazyColumn`, biểu mẫu `OutlinedTextField`.

## Ô lịch tháng
- Hôm nay: nền xanh rêu nhạt; đang chọn: nền hồng đỏ nhạt; ngoài tháng: chữ mờ.
- Ngày lễ công: số ngày màu đỏ son; mùng 1/Rằm: chữ âm màu primary; ngoài ra hiển thị d/m âm nhỏ.
- Chấm xanh rêu (tối đa 3) cho sự kiện.

## Tiếp cận
Nút tối thiểu 48dp (IconButton/Material), chữ nội dung 15–17sp, ngày lớn 44sp. Cần kiểm tra thực tế với TalkBack và cỡ chữ lớn trên thiết bị — chưa kiểm thử trong môi trường này.
