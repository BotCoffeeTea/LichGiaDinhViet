package vn.lichgiadinhviet.calendar

import java.time.LocalDate
import kotlin.math.floor

/**
 * Vietnamese lunar calendar engine using UTC+7 (Asia/Ho_Chi_Minh) civil time.
 *
 * Algorithm: astronomical lunar calendar after Ho Ngoc Duc's "amlich"
 * reference implementation (2006), which itself follows Meeus. The civil
 * calendar of Vietnam differs from China's when the new moon or a trung khí
 * falls between 00:00 and 01:00 local time of the two time zones.
 */
class VietnameseCalendarEngineImpl(
    override val supportedYears: IntRange = 1900..2100,
    private val tzHours: Double = Astronomy.TZ_HOURS,
) : VietnameseCalendarEngine {

    private val minEpochDay = LocalDate.of(supportedYears.first, 1, 1).toEpochDay()
    private val maxEpochDay = LocalDate.of(supportedYears.last + 1, 1, 1).toEpochDay() - 1

    override fun solarToLunar(date: LocalDate): LunarDate {
        require(date.toEpochDay() in minEpochDay..maxEpochDay) {
            "Ngày ${date} nằm ngoài phạm vi hỗ trợ ${supportedYears.first}–${supportedYears.last}"
        }
        val dayNumber = Astronomy.jdnFromEpochDay(date.toEpochDay())
        var kMonth = Astronomy.newMoonK(dayNumber)
        while (newMoonDay(kMonth) > dayNumber) kMonth -= 1
        while (newMoonDay(kMonth + 1) <= dayNumber) kMonth += 1
        val monthStart = newMoonDay(kMonth)

        var a11 = lunarMonth11(date.year)
        var b11 = a11
        val lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = date.year
            a11 = lunarMonth11(date.year - 1)
        } else {
            lunarYear = date.year + 1
            b11 = lunarMonth11(date.year + 1)
        }

        val lunarDay = (dayNumber - monthStart + 1).toInt()
        val diff = floor((monthStart - a11).toDouble() / 29.0).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = leapMonthOffset(a11)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) lunarLeap = true
            }
        }
        var year = lunarYear
        if (lunarMonth > 12) lunarMonth -= 12
        if (lunarMonth >= 11 && diff < 4) year -= 1

        val monthLength = (newMoonDay(kMonth + 1) - monthStart).toInt()
        return LunarDate(lunarDay, lunarMonth, year, lunarLeap, monthLength)
    }

    override fun lunarToSolar(lunarDate: LunarDate): SolarDateResult {
        val ld = lunarDate
        if (ld.year !in supportedYears) {
            return SolarDateResult.OutOfRange(supportedYears)
        }
        if (ld.month !in 1..12) {
            return SolarDateResult.InvalidDate("Tháng âm lịch phải từ 1 đến 12")
        }
        if (ld.day < 1) {
            return SolarDateResult.InvalidDate("Ngày âm lịch phải lớn hơn 0")
        }
        val a11: Long
        val b11: Long
        if (ld.month < 11) {
            a11 = lunarMonth11(ld.year - 1)
            b11 = lunarMonth11(ld.year)
        } else {
            a11 = lunarMonth11(ld.year)
            b11 = lunarMonth11(ld.year + 1)
        }
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var off = ld.month - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365) {
            val leapOff = leapMonthOffset(a11)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (ld.isLeapMonth && ld.month != leapMonth) {
                return SolarDateResult.InvalidDate("Năm ${ld.year} không có tháng ${ld.month} nhuận")
            } else if (ld.isLeapMonth || off >= leapOff) {
                off += 1
            }
        } else if (ld.isLeapMonth) {
            return SolarDateResult.InvalidDate("Năm ${ld.year} không có tháng nhuận")
        }
        val monthStart = newMoonDay(k + off)
        val monthEnd = newMoonDay(k + off + 1)
        val monthLength = (monthEnd - monthStart).toInt()
        if (ld.day > monthLength) {
            return SolarDateResult.InvalidDate(
                "Tháng ${ld.month}${if (ld.isLeapMonth) " nhuận" else ""} năm ${ld.year} chỉ có $monthLength ngày",
            )
        }
        val epochDay = Astronomy.epochDayFromJdn(monthStart + ld.day - 1)
        if (epochDay !in minEpochDay..maxEpochDay) {
            return SolarDateResult.OutOfRange(supportedYears)
        }
        return SolarDateResult.Success(LocalDate.ofEpochDay(epochDay))
    }

    override fun getCanChi(date: LocalDate): CanChiInfo {
        val lunar = solarToLunar(date)
        val jdn = Astronomy.jdnFromEpochDay(date.toEpochDay())
        val year = CanChiRules.year(lunar.year)
        return CanChiInfo(
            day = CanChiRules.day(jdn),
            month = CanChiRules.month(lunar.year, lunar.month),
            year = year,
            zodiac = year.chi,
        )
    }

    override fun getSolarTerms(date: LocalDate): SolarTermInfo? =
        getSolarTermsInYear(date.year).firstOrNull { it.date == date }

    override fun getSolarTermsInYear(year: Int): List<SolarTermInfo> =
        SolarTermCalculator.termsInYear(year, tzHours)

    override fun getHoangDaoHours(date: LocalDate): List<HoangDaoHour> =
        HoangDaoRules.hoangDaoHours(Astronomy.jdnFromEpochDay(date.toEpochDay()))

    override fun getHacDaoHours(date: LocalDate): List<HoangDaoHour> =
        HoangDaoRules.hacDaoHours(Astronomy.jdnFromEpochDay(date.toEpochDay()))

    override fun getLunarMonthInfo(year: Int, month: Int, isLeapMonth: Boolean): LunarMonthInfo? {
        if (year !in supportedYears || month !in 1..12) return null
        val first = lunarToSolar(LunarDate(1, month, year, isLeapMonth))
        if (first !is SolarDateResult.Success) return null
        val startJdn = Astronomy.jdnFromEpochDay(first.date.toEpochDay())
        var k = Astronomy.newMoonK(startJdn)
        while (newMoonDay(k) < startJdn) k += 1
        while (newMoonDay(k) > startJdn) k -= 1
        val next = newMoonDay(k + 1)
        val length = (next - startJdn).toInt()
        return LunarMonthInfo(
            year = year,
            month = month,
            isLeapMonth = isLeapMonth,
            startDate = first.date,
            endDate = LocalDate.ofEpochDay(Astronomy.epochDayFromJdn(next - 1)),
            length = length,
        )
    }

    private fun newMoonDay(k: Int): Long = Astronomy.newMoonLocalDay(k, tzHours)

    /** Start day of lunar month 11 (the month containing Đông chí) of solar year [year]. */
    private fun lunarMonth11(year: Int): Long {
        val dec31 = LocalDate.of(year, 12, 31).toEpochDay()
        val off = Astronomy.jdnFromEpochDay(dec31) - 2415021L
        val k = floor(off / 29.530588853).toInt()
        var nm = newMoonDay(k)
        if (Astronomy.majorTermIndexAtLocalDay(nm, tzHours) >= 9) {
            nm = newMoonDay(k - 1)
        }
        return nm
    }

    /** Index (1-based month after month 11) of the leap month in a 13-month year. */
    private fun leapMonthOffset(a11: Long): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var i = 1
        var arc = Astronomy.majorTermIndexAtLocalDay(newMoonDay(k + i), tzHours)
        do {
            val last = arc
            i++
            arc = Astronomy.majorTermIndexAtLocalDay(newMoonDay(k + i), tzHours)
            if (arc == last) break
        } while (i < 14)
        return i - 1
    }
}

/** Finds the exact Vietnamese local date on which each solar term begins. */
internal object SolarTermCalculator {
    fun termsInYear(year: Int, tzHours: Double): List<SolarTermInfo> {
        val result = ArrayList<SolarTermInfo>(24)
        val jan1Ut = LocalDate.of(year, 1, 1).toEpochDay() + 2440587.5
        for (index in 0 until 24) {
            val longitude = SolarTermNames.longitudeFor(index)
            // Sun longitude on Jan 1 is about 280°. Days to reach `longitude`.
            val delta = ((longitude - 280.0) % 360.0 + 360.0) % 360.0
            var jd = jan1Ut + delta / 0.9856
            // Refine by bisection on f(jd) = signed angular difference to target in (-180, 180].
            var lo = jd - 4.0
            var hi = jd + 4.0
            fun diff(x: Double): Double {
                var d = Astronomy.sunLongitudeDeg(x) - longitude
                while (d > 180.0) d -= 360.0
                while (d < -180.0) d += 360.0
                return d
            }
            repeat(60) {
                val mid = (lo + hi) / 2.0
                if (diff(mid) < 0) lo = mid else hi = mid
            }
            jd = (lo + hi) / 2.0
            val localJdn = floor(jd + tzHours / 24.0 + 0.5).toLong()
            val date = LocalDate.ofEpochDay(Astronomy.epochDayFromJdn(localJdn))
            // Only terms that begin in this solar year belong to the list.
            if (date.year == year) {
                result += SolarTermInfo(
                    index = index,
                    name = SolarTermNames.NAMES[index],
                    longitude = longitude,
                    isMajor = SolarTermNames.isMajor(index),
                    date = date,
                )
            }
        }
        return result
    }
}
