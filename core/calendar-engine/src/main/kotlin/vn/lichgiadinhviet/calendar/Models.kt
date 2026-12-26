package vn.lichgiadinhviet.calendar

import java.time.LocalDate

/** A date in the Vietnamese lunar calendar. */
data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean,
    val monthLength: Int = 0,
)

/** Result of converting a lunar date back to the solar calendar. */
sealed interface SolarDateResult {
    data class Success(val date: LocalDate) : SolarDateResult
    data class InvalidDate(val reason: String) : SolarDateResult
    data class OutOfRange(val supportedRange: IntRange) : SolarDateResult
}

/** A Can (Heavenly Stem) / Chi (Earthly Branch) pair, for example "Giáp Thìn". */
data class CanChi(val can: String, val chi: String) {
    val name: String get() = "$can $chi"
}

data class CanChiInfo(
    val day: CanChi,
    val month: CanChi,
    val year: CanChi,
    /** Con giáp of the lunar year, for example "Thìn". */
    val zodiac: String,
)

data class SolarTermInfo(
    /** 0-based position in the calendar-year order starting with Tiểu hàn. */
    val index: Int,
    val name: String,
    /** Solar longitude in degrees, 0..345 step 15. */
    val longitude: Int,
    /** True for trung khí (multiples of 30°). */
    val isMajor: Boolean,
    /** Vietnamese local date on which the term begins. */
    val date: LocalDate,
)

data class HoangDaoHour(
    val branch: String,
    /** Start hour in 24h clock, 0..23 (Tý starts at 23). */
    val startHour: Int,
    /** End hour in 24h clock, 0..23. Tý ends at 1. */
    val endHour: Int,
    val rangeLabel: String,
) {
    val label: String get() = "Giờ $branch ($rangeLabel)"
}

data class LunarMonthInfo(
    val year: Int,
    val month: Int,
    val isLeapMonth: Boolean,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val length: Int,
)

data class Holiday(
    val name: String,
    val solarDate: LocalDate,
    /** True for official public holidays under Vietnamese labour law. */
    val isPublicHoliday: Boolean,
)

/**
 * Vietnamese lunar calendar engine. Pure JVM, independent of Android and Compose.
 *
 * Supported range: [supportedYears] (default lunar years 1900..2100).
 */
interface VietnameseCalendarEngine {
    val supportedYears: IntRange

    fun solarToLunar(date: LocalDate): LunarDate

    fun lunarToSolar(lunarDate: LunarDate): SolarDateResult

    fun getCanChi(date: LocalDate): CanChiInfo

    /** The solar term (tiết khí) that starts on [date], or null. */
    fun getSolarTerms(date: LocalDate): SolarTermInfo?

    /** All 24 solar terms whose start date falls in the given solar year. */
    fun getSolarTermsInYear(year: Int): List<SolarTermInfo>

    fun getHoangDaoHours(date: LocalDate): List<HoangDaoHour>

    fun getHacDaoHours(date: LocalDate): List<HoangDaoHour>

    fun getLunarMonthInfo(year: Int, month: Int, isLeapMonth: Boolean): LunarMonthInfo?
}
