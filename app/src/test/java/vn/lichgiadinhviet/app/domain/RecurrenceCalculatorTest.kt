package vn.lichgiadinhviet.app.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.lichgiadinhviet.app.data.local.EventEntity
import vn.lichgiadinhviet.app.data.local.EventExceptionEntity
import vn.lichgiadinhviet.app.data.repository.BackupPackage
import vn.lichgiadinhviet.calendar.LunarDate
import vn.lichgiadinhviet.calendar.SolarDateResult
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngineImpl
import java.time.LocalDate

class RecurrenceCalculatorTest {
    private val engine = VietnameseCalendarEngineImpl()
    private val today = LocalDate.of(2024, 1, 1)

    private fun event(
        title: String = "Sự kiện",
        type: String = "LUNAR",
        day: Int,
        month: Int,
        year: Int? = null,
        leap: Boolean = false,
        recurrence: String = "YEARLY",
        policy: String = RecurrenceCalculator.POLICY_SKIP,
    ) = EventEntity(
        id = "e1", title = title, categoryId = null, calendarType = type,
        day = day, month = month, year = year, isLeapMonth = leap,
        recurrence = recurrence, invalidDatePolicy = policy, notes = "",
        memberId = null, createdAt = 0, updatedAt = 0,
    )

    private fun dates(event: EventEntity, from: LocalDate, to: LocalDate, exceptions: List<EventExceptionEntity> = emptyList()) =
        RecurrenceCalculator.occurrencesInRange(event, exceptions, from, to, engine, today).map { it.date }

    @Test
    fun lunarYearlyRecurrenceRecomputesEachYear() {
        val e = event(day = 15, month = 8) // Trung Thu
        val got = dates(e, LocalDate.of(2024, 1, 1), LocalDate.of(2028, 12, 31))
        assertEquals(5, got.size)
        for ((i, y) in (2024..2028).withIndex()) {
            val expected = (engine.lunarToSolar(LunarDate(15, 8, y, false)) as SolarDateResult.Success).date
            assertEquals("Năm $y", expected, got[i])
            val lunar = engine.solarToLunar(got[i])
            assertEquals(15, lunar.day)
            assertEquals(8, lunar.month)
            assertEquals(y, lunar.year)
        }
        // Not a fixed 365-day step
        val gaps = got.zipWithNext { a, b -> java.time.temporal.ChronoUnit.DAYS.between(a, b) }
        assertTrue(gaps.any { it != 365L })
    }

    @Test
    fun leapMonthEventOnlyOccursInYearsWithThatLeapMonth() {
        val e = event(day = 10, month = 2, leap = true)
        val got = dates(e, LocalDate.of(2020, 1, 1), LocalDate.of(2026, 12, 31))
        // 2023 has leap month 2; 2025 leap month 6; 2020 leap 4 -> only 2023
        assertEquals(listOf(LocalDate.of(2023, 3, 31)), got)
        assertEquals(false, engine.solarToLunar(got[0]).isLeapMonth.not())
    }

    @Test
    fun day30InShortMonthFollowsPolicy() {
        val skip = event(day = 30, month = 1, policy = RecurrenceCalculator.POLICY_SKIP)
        val lastDay = event(day = 30, month = 1, policy = RecurrenceCalculator.POLICY_USE_LAST_DAY)
        // Tháng Giêng 2024 has 29 days (Tết 10/02/2024)
        val monthLen = engine.getLunarMonthInfo(2024, 1, false)!!.length
        assertEquals(29, monthLen)
        val r2024 = LocalDate.of(2024, 2, 10)
        val skipDates = dates(skip, r2024, LocalDate.of(2024, 4, 30))
        assertTrue(LocalDate.of(2024, 3, 9) !in skipDates) // 30/1/2024 does not exist
        val lastDates = dates(lastDay, r2024, LocalDate.of(2024, 4, 30))
        assertEquals(engine.getLunarMonthInfo(2024, 1, false)!!.endDate, lastDates.first())
        assertEquals(29, engine.solarToLunar(lastDates.first()).day)
        // 2025 tháng Giêng has 30 days -> 30/1/2025 exists = 2025-02-27
        val d2025 = dates(skip, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 31))
        assertEquals(1, d2025.size)
        assertEquals(30, engine.solarToLunar(d2025[0]).day)
        assertEquals(1, engine.solarToLunar(d2025[0]).month)
    }

    @Test
    fun exceptionsSkipAndOverrideOneOccurrenceOnly() {
        val e = event(day = 10, month = 1, year = 2024, title = "Giỗ ông")
        val occurrences = dates(e, LocalDate.of(2024, 1, 1), LocalDate.of(2026, 12, 31))
        assertEquals(3, occurrences.size)
        val first = occurrences[0]
        val skip = listOf(EventExceptionEntity("x1", e.id, first.toEpochDay(), "SKIP"))
        val afterSkip = dates(e, LocalDate.of(2024, 1, 1), LocalDate.of(2026, 12, 31), skip)
        assertEquals(occurrences.drop(1), afterSkip)

        val override = listOf(
            EventExceptionEntity("x2", e.id, occurrences[1].toEpochDay(), "OVERRIDE", "Giỗ ông (dời)", occurrences[1].plusDays(2).toEpochDay(), "Cúng tại nhà"),
        )
        val afterOverride = RecurrenceCalculator.occurrencesInRange(e, override, LocalDate.of(2024, 1, 1), LocalDate.of(2026, 12, 31), engine, today)
        assertEquals(3, afterOverride.size)
        assertEquals(occurrences[1].plusDays(2), afterOverride[1].date)
        assertEquals("Giỗ ông (dời)", afterOverride[1].title)
        assertTrue(afterOverride[1].isOverride)
        // Other years unchanged
        assertEquals(occurrences[0], afterOverride[0].date)
        assertEquals(occurrences[2], afterOverride[2].date)
        assertEquals("Giỗ ông", afterOverride[0].title)
    }

    @Test
    fun solarYearlySkipsFebruary29InNonLeapYears() {
        val e = event(type = "SOLAR", day = 29, month = 2, year = 2024)
        val got = dates(e, LocalDate.of(2024, 1, 1), LocalDate.of(2028, 12, 31))
        assertEquals(listOf(LocalDate.of(2024, 2, 29), LocalDate.of(2028, 2, 29)), got)
    }

    @Test
    fun oneTimeEventAndNextOccurrence() {
        val oneTime = event(type = "SOLAR", day = 2, month = 9, year = 2024, recurrence = "NONE")
        assertEquals(listOf(LocalDate.of(2024, 9, 2)), dates(oneTime, LocalDate.of(2024, 1, 1), LocalDate.of(2030, 1, 1)))
        assertNull(RecurrenceCalculator.nextOccurrence(oneTime, emptyList(), LocalDate.of(2024, 9, 3), engine))
        val next = RecurrenceCalculator.nextOccurrence(oneTime, emptyList(), LocalDate.of(2024, 1, 1), engine)
        assertEquals(LocalDate.of(2024, 9, 2), next?.date)
    }

    @Test
    fun lunarNewYearEventRecursForEveryReferenceYear() {
        val tet = event(title = "Tết", day = 1, month = 1)
        val got = dates(tet, LocalDate.of(2024, 1, 1), LocalDate.of(2030, 12, 31))
        assertEquals(
            listOf("2024-02-10", "2025-01-29", "2026-02-17", "2027-02-06", "2028-01-26", "2029-02-13", "2030-02-02"),
            got.map { it.toString() },
        )
    }

    @Test
    fun memorialCalculatorFindsNextLunarMemorial() {
        val next = MemorialCalculator.nextAnniversary("LUNAR", 10, 3, false, engine, LocalDate.of(2024, 4, 1))
        // Giỗ Tổ 10/3/2024 = 18/4/2024
        assertEquals(LocalDate.of(2024, 4, 18), next?.solarDate)
        assertEquals(17L, next?.daysLeft)
        val next2025 = MemorialCalculator.nextAnniversary("LUNAR", 10, 3, false, engine, LocalDate.of(2024, 4, 19))
        assertEquals(2025, next2025?.solarDate?.year)
    }

    @Test
    fun backupPackageSerializesAndDeserializes() {
        val e = event(day = 15, month = 8)
        val pkg = BackupPackage(exportedAt = 123L, events = listOf(e), categories = emptyList())
        val text = Json.encodeToString(pkg)
        val back = Json.decodeFromString<BackupPackage>(text)
        assertEquals(BackupPackage.FORMAT, back.format)
        assertEquals(listOf(e), back.events)
    }
}
