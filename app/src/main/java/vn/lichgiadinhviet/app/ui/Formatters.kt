package vn.lichgiadinhviet.app.ui

import vn.lichgiadinhviet.app.data.local.EventEntity
import vn.lichgiadinhviet.calendar.CanChi
import vn.lichgiadinhviet.calendar.LunarDate
import java.time.DayOfWeek
import java.time.LocalDate

object VietnameseText {
    private val weekdays = listOf("Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật")
    private val shortWeekdays = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    private val months = listOf("Giêng", "Hai", "Ba", "Tư", "Năm", "Sáu", "Bảy", "Tám", "Chín", "Mười", "Mười một", "Chạp")

    fun weekday(date: LocalDate): String = weekdays[date.dayOfWeek.value - 1]
    fun shortWeekday(dow: DayOfWeek): String = shortWeekdays[dow.value - 1]
    fun lunarMonthName(month: Int, leap: Boolean): String = "tháng ${months[month - 1]}" + if (leap) " nhuận" else ""
    fun formatLunar(l: LunarDate): String =
        "${l.day} ${lunarMonthName(l.month, l.isLeapMonth)} năm ${CanChi(CanChiNames.CAN[(l.year - 4).mod(10)], CanChiNames.CHI[(l.year - 4).mod(12)]).chi}"

    fun lunarShort(l: LunarDate): String = if (l.day == 1) "${l.month}/${if (l.isLeapMonth) "N" else ""}" else "${l.day}/${l.month}"
    fun recurrenceLabel(r: String): String = when (r) {
        "DAILY" -> "Hàng ngày"
        "WEEKLY" -> "Hàng tuần"
        "MONTHLY" -> "Hàng tháng"
        "YEARLY" -> "Hàng năm"
        else -> "Không lặp"
    }
    fun policyLabel(p: String): String = when (p) {
        "USE_LAST_DAY" -> "Lấy ngày cuối tháng"
        "USE_FIRST_DAY" -> "Lấy mùng 1 tháng sau"
        else -> "Bỏ qua năm đó"
    }
    fun relationshipLabel(t: String): String = when (t) {
        "GRANDPARENT" -> "Ông/Bà"
        "PARENT" -> "Cha/Mẹ"
        "SPOUSE" -> "Vợ/Chồng"
        "CHILD" -> "Con"
        "SIBLING" -> "Anh/Chị/Em"
        "AUNT_UNCLE" -> "Cô/Dì/Chú/Bác"
        else -> "Họ hàng khác"
    }
    fun eventDateLabel(event: EventEntity): String {
        val base = "${event.day}/${event.month}" +
            (if (event.calendarType == "LUNAR" && event.isLeapMonth) " nhuận" else "") +
            (if (event.year != null) "/${event.year}" else "")
        return base + if (event.calendarType == "LUNAR") " âm" else " dương"
    }
}

private object CanChiNames {
    val CAN = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val CHI = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
}
