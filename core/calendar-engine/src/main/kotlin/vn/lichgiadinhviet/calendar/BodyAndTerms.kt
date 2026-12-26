package vn.lichgiadinhviet.calendar

/** Solar terms (24 tiết khí) names ordered by solar longitude 285°, 300°, ... 270°. */
object SolarTermNames {
    /**
     * Index 0 = Tiểu hàn (285°). Each next term adds 15° of solar longitude.
     * Matches the 24 solar terms table of the Hong Kong Observatory.
     */
    val NAMES: List<String> = listOf(
        "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy",
        "Kinh trập", "Xuân phân", "Thanh minh", "Cốc vũ",
        "Lập hạ", "Tiểu mãn", "Mang chủng", "Hạ chí",
        "Tiểu thử", "Đại thử", "Lập thu", "Xử thử",
        "Bạch lộ", "Thu phân", "Hàn lộ", "Sương giáng",
        "Lập đông", "Tiểu tuyết", "Đại tuyết", "Đông chí",
    )

    fun longitudeFor(index: Int): Int = (285 + index * 15) % 360

    fun indexForLongitude(longitude: Int): Int = ((longitude - 285 + 360) % 360) / 15

    /** Trung khí (major solar term): longitude is a multiple of 30°. */
    fun isMajor(index: Int): Boolean = longitudeFor(index) % 30 == 0
}

object VietnameseHolidays {
    data class LuniHoliday(val day: Int, val month: Int, val name: String, val isPublic: Boolean)

    /** Fixed Gregorian-date holidays. */
    fun solarHolidays(date: java.time.LocalDate): List<Pair<String, Boolean>> {
        val list = mutableListOf<Pair<String, Boolean>>()
        when (date.monthValue to date.dayOfMonth) {
            1 to 1 -> list += "Tết Dương lịch" to true
            4 to 30 -> list += "Ngày Giải phóng miền Nam" to true
            5 to 1 -> list += "Ngày Quốc tế Lao động" to true
            9 to 2 -> list += "Quốc khánh" to true
            3 to 8 -> list += "Ngày Quốc tế Phụ nữ" to false
            10 to 20 -> list += "Ngày Phụ nữ Việt Nam" to false
            11 to 20 -> list += "Ngày Nhà giáo Việt Nam" to false
            12 to 22 -> list += "Ngày Quân đội nhân dân Việt Nam" to false
        }
        return list
    }

    /** Fixed lunar-date holidays and traditional observances. */
    val LUNAR_HOLIDAYS: List<LuniHoliday> = listOf(
        LuniHoliday(1, 1, "Tết Nguyên Đán", true),
        LuniHoliday(2, 1, "Mùng 2 Tết", true),
        LuniHoliday(3, 1, "Mùng 3 Tết", true),
        LuniHoliday(10, 3, "Giỗ Tổ Hùng Vương", true),
        LuniHoliday(15, 4, "Lễ Phật Đản", false),
        LuniHoliday(5, 5, "Tết Đoan Ngọ", false),
        LuniHoliday(15, 7, "Lễ Vu Lan", false),
        LuniHoliday(15, 8, "Tết Trung Thu", false),
        LuniHoliday(23, 12, "Ngày Ông Công Ông Táo", false),
    )

    /** Tết Eve (29 or 30 tháng Chạp): last day of the lunar year. */
    const val TET_EVE_NAME = "Giao thừa"
}
