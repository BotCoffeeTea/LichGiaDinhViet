# CALENDAR ALGORITHM — Bộ máy lịch âm Việt Nam

## Phạm vi
Lunar years 1900–2100, múi giờ UTC+7 (`Asia/Ho_Chi_Minh`). Ngoài phạm vi: `solarToLunar` ném `IllegalArgumentException`; `lunarToSolar` trả `SolarDateResult.OutOfRange`. Ngày không tồn tại trả `InvalidDate` kèm lý do.

## Thuật toán
Nguồn: Jean Meeus, *Astronomical Algorithms* (2nd ed., 1998), ch. 25 (hoàng kinh Mặt Trời) và ch. 49 (pha Mặt Trăng), dạng rút gọn theo mã tham chiếu “amlich” của Hồ Ngọc Đức (2006). Mã Kotlin viết mới.

1. **Thời điểm sóc thứ k** (`Astronomy.newMoonJulianDay(k)`) — công thức Meeus với các hạng chính và hiệu chỉnh ΔT; độ chính xác vài phút cho 1900–2100.
2. **Ngày sóc theo giờ Việt Nam**: `JDN = floor(JD_sóc + 0.5 + 7/24)`.
3. **Hoàng kinh Mặt Trời** (`sunLongitudeRad`) tại nửa đêm địa phương: `jd = JDN − 0.5 − 7/24`.
4. **Trung khí**: chia hoàng kinh thành 12 khoang 30° (`floor(độ/30)`). Tháng 11 là tháng chứa Đông chí (270°): chọn ngày sóc cuối năm; nếu khoang ≥ 9 (tức đã qua Điểm Đông chí) thì lùi một tháng.
5. **Tháng nhuận**: năm âm có 13 tháng khi khoảng cách tháng 11 năm nay và năm sau > 365 ngày. Tháng nhuận là tháng đầu tiên sau tháng 11 không chứa trung khí (khoang trung khí ở đầu tháng này trùng với đầu tháng trước).
6. **Dương → âm**: tìm ngày sóc đầu tháng chứa ngày; đếm tháng từ tháng 11 năm đó; gán tháng nhuận và năm âm.
7. **Âm → dương**: từ năm/tháng/nhuận xác định tháng 11 gần nhất, tính ngày sóc đầu tháng, cộng `ngày − 1`; kiểm tra tháng nhuận tồn tại và ngày ≤ độ dài tháng (29/30).
8. **Can Chi**: ngày theo chu kỳ 60 từ JDN (`(JDN + 49) mod 60`, 10/02/2024 = Giáp Thìn); tháng theo can năm và số tháng (tháng Giêng = Dần, nhuận cùng Can Chi với tháng gốc); năm `(năm − 4) mod 60`.
9. **Tiết khí**: 24 tên theo hoàng kinh 285°, 300°, … 270°; mốc giao tiết tìm bằng chia đôi trên hàm hoàng kinh (chính xác vài phút); ngày giao = ngày dân dụng UTC+7. Trung khí là bội số 30°.
10. **Giờ hoàng đạo / hắc đạo**: bảng truyền thống theo chi ngày (6 giờ tốt/ngày; 6 giờ còn lại là hắc đạo). Nguồn: thientue.vn và giohoangdao.vn (hai nguồn khớp nhau về giờ). Đây là quy ước dân gian, không phải dữ liệu thiên văn.

## Vì sao lịch Việt khác lịch Trung Quốc
Do UTC+7 so với UTC+8: khi sóc hoặc trung khí rơi giữa 00:00–01:00 giờ Trung Quốc, ngày dân dụng Việt Nam lệch một ngày (hoặc cả tháng nhuận). Ví dụ đã kiểm chứng: Tết 1968 (29/1), Tết 1985 (21/1; Trung Quốc 20/2), Tết 2007 (17/2), Tết 2030 (2/2). Không dùng lịch Trung Quốc thay thế.

## Giới hạn
- Công thức Meeus rút gọn chính xác vài phút; trường hợp sóc/tiết cách nửa đêm vài phút có thể nhạy cảm — được ghi nhận là rủi ro, cần đối chiếu thêm nếu mở rộng.
- ΔT dùng đa thức xấp xỉ trong mã amlich.
- Độ chính xác 2051–2100 chưa được kiểm chứng độc lập (xem `CALENDAR_VALIDATION.md`).
