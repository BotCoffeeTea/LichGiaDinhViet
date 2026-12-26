package vn.lichgiadinhviet.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class EngineBehaviorTest {
    private val engine = VietnameseCalendarEngineImpl()

    @Test
    fun reverseConversionIsConsistentForEveryDay1900to2100() {
        val start = LocalDate.of(1901, 1, 1)
        val end = LocalDate.of(2099, 12, 31)
        var date = start
        var count = 0
        while (!date.isAfter(end)) {
            val lunar = engine.solarToLunar(date)
            assertTrue(lunar.day in 1..lunar.monthLength)
            assertTrue(lunar.monthLength == 29 || lunar.monthLength == 30)
            assertTrue(lunar.month in 1..12)
            val back = engine.lunarToSolar(lunar)
            assertEquals("Round trip failed at $date -> $lunar", SolarDateResult.Success(date), back)
            date = date.plusDays(1)
            count++
        }
        assertEquals(199 * 365 + 49, count) // leap years 1904..2096 incl. 2000
    }

    @Test
    fun monthLengthMatchesConsecutiveMonthStarts() {
        val t = LocalDate.of(2024, 1, 1)
        for (m in 0 until 36) {
            val d = t.plusMonths(m.toLong()).withDayOfMonth(1)
            val startLunar = engine.solarToLunar(d)
            // first day of a lunar month must be day 1 of the following day's month or itself
            if (startLunar.day == 1) {
                val nextMonthStart = d.plusDays(startLunar.monthLength.toLong())
                val nextLunar = engine.solarToLunar(nextMonthStart)
                assertEquals("Ngày đầu tháng kế tiếp sau $d", 1, nextLunar.day)
                val lastLunar = engine.solarToLunar(d.plusDays(startLunar.monthLength - 1L))
                assertEquals("Ngày cuối tháng $d", startLunar.monthLength, lastLunar.day)
                assertEquals(startLunar.monthLength, lastLunar.monthLength)
            }
        }
    }

    @Test
    fun outOfRangeAndInvalidInputs() {
        assertTrue(engine.lunarToSolar(LunarDate(1, 1, 1899, false)) is SolarDateResult.OutOfRange)
        assertTrue(engine.lunarToSolar(LunarDate(1, 1, 2101, false)) is SolarDateResult.OutOfRange)
        assertTrue(engine.lunarToSolar(LunarDate(31, 1, 2024, false)) is SolarDateResult.InvalidDate)
        assertTrue(engine.lunarToSolar(LunarDate(0, 1, 2024, false)) is SolarDateResult.InvalidDate)
        assertTrue(engine.lunarToSolar(LunarDate(1, 13, 2024, false)) is SolarDateResult.InvalidDate)
        assertTrue(engine.lunarToSolar(LunarDate(30, 1, 2024, false)) is SolarDateResult.InvalidDate) // tháng Giêng 2024 có 29 ngày
        assertNull(engine.getLunarMonthInfo(2200, 1, false))
    }

    @Test
    fun firstAndLastDayOfLunarMonthAndYear() {
        // 30/1/2024 = 30 tháng Chạp năm Quý Mão 2023 (month has 30 days)
        val lastDay = engine.solarToLunar(LocalDate.of(2024, 2, 9))
        assertEquals(LunarDate(30, 12, 2023, false, 30), lastDay)
        // Last day of year 2024 (Giáp Thìn) is 28/1/2025 (29 tháng Chạp)
        val lastDay2024 = engine.solarToLunar(LocalDate.of(2025, 1, 28))
        assertEquals(29, lastDay2024.day)
        assertEquals(12, lastDay2024.month)
        assertEquals(2024, lastDay2024.year)
        // 15/8/2024 (Trung Thu) = 17/9/2024
        val midAutumn = engine.solarToLunar(LocalDate.of(2024, 9, 17))
        assertEquals(LunarDate(15, 8, 2024, false, 30), midAutumn)
        // Mùng 1 and Rằm detection
        assertTrue(engine.solarToLunar(LocalDate.of(2024, 9, 3)).day == 1)
        assertTrue(engine.solarToLunar(LocalDate.of(2024, 9, 17)).day == 15)
    }

    @Test
    fun canChiKnownDates() {
        // 10/02/2024: ngày Giáp Thìn, tháng Bính Dần, năm Giáp Thìn
        val cc = engine.getCanChi(LocalDate.of(2024, 2, 10))
        assertEquals("Giáp Thìn", cc.day.name)
        assertEquals("Bính Dần", cc.month.name)
        assertEquals("Giáp Thìn", cc.year.name)
        assertEquals("Thìn", cc.zodiac)

        // 29/01/2025: ngày Mậu Tuất, tháng Mậu Dần, năm Ất Tỵ
        val cc2 = engine.getCanChi(LocalDate.of(2025, 1, 29))
        assertEquals("Mậu Tuất", cc2.day.name)
        assertEquals("Mậu Dần", cc2.month.name)
        assertEquals("Ất Tỵ", cc2.year.name)

        // Leap month carries the same Can Chi month
        val leap = engine.getCanChi(LocalDate.of(2023, 3, 22))
        val regular = engine.getCanChi(LocalDate.of(2023, 2, 20))
        assertEquals(regular.month, leap.month)
        assertEquals("Ất Mão", leap.month.name)
    }

    @Test
    fun hoangDaoHoursFollowTraditionalTable() {
        // 2024-02-10 is Giáp Thìn day -> branch Thìn: Dần Thìn Tỵ Thân Dậu Hợi
        val hours = engine.getHoangDaoHours(LocalDate.of(2024, 2, 10))
        assertEquals(listOf("Dần", "Thìn", "Tỵ", "Thân", "Dậu", "Hợi"), hours.map { it.branch })
        assertEquals(6, hours.size)
        // Tý hour starts 23:00 and ends 01:00
        val ty = HoangDaoRules.toHour(0)
        assertEquals(23, ty.startHour)
        assertEquals(1, ty.endHour)
        assertEquals("Giờ Tý (23:00–01:00)", ty.label)
        // Excluded branches form the six hắc đạo hours
        val hac = engine.getHacDaoHours(LocalDate.of(2024, 2, 10))
        assertEquals(6, hac.size)
        assertTrue(hac.map { it.branch }.none { it in hours.map { h -> h.branch } })
        // Every day branch has exactly 6 good hours
        for (d in 0 until 60) {
            val day = LocalDate.of(2024, 1, 1).plusDays(d.toLong())
            assertEquals(6, engine.getHoangDaoHours(day).size)
            assertEquals(6, engine.getHacDaoHours(day).size)
        }
    }

    @Test
    fun solarTermsAreOrderedAndMajorFlagsCorrect() {
        val terms = engine.getSolarTermsInYear(2025)
        assertEquals(24, terms.size)
        for (i in 0 until 23) {
            assertTrue(terms[i].date.isBefore(terms[i + 1].date))
        }
        assertEquals(12, terms.count { it.isMajor })
        assertEquals("Xuân phân", terms.first { it.longitude == 0 }.name)
        assertEquals("Đông chí", terms.first { it.longitude == 270 }.name)
        assertTrue(terms.first { it.longitude == 270 }.isMajor)
        assertFalse(terms.first { it.longitude == 285 }.isMajor)
        assertNotNull(engine.getSolarTerms(terms[0].date))
        assertNull(engine.getSolarTerms(LocalDate.of(2025, 12, 31)))
    }

    @Test
    fun holidaysBasic() {
        assertTrue(VietnameseHolidays.solarHolidays(LocalDate.of(2024, 9, 2)).any { it.first == "Quốc khánh" && it.second })
        assertTrue(VietnameseHolidays.LUNAR_HOLIDAYS.any { it.day == 10 && it.month == 3 && it.isPublic })
    }
}
