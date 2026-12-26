package vn.lichgiadinhviet.app.domain

import vn.lichgiadinhviet.app.data.local.EventEntity
import vn.lichgiadinhviet.app.data.local.EventExceptionEntity
import vn.lichgiadinhviet.calendar.LunarDate
import vn.lichgiadinhviet.calendar.SolarDateResult
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngine
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** One computed occurrence of an event, including per-occurrence overrides. */
data class Occurrence(
    val date: LocalDate,
    val title: String,
    val isOverride: Boolean = false,
    val note: String = "",
)

/**
 * Computes the occurrences of solar and lunar events.
 *
 * Lunar recurrence is recalculated for every lunar year through the calendar
 * engine. It never adds 365 days. Invalid recurring lunar dates (day 30 in a
 * 29-day month, or a leap month that does not exist in a year) follow the
 * event's explicit [EventEntity.invalidDatePolicy].
 */
object RecurrenceCalculator {
    const val POLICY_SKIP = "SKIP"
    const val POLICY_USE_LAST_DAY = "USE_LAST_DAY"
    const val POLICY_USE_FIRST_DAY = "USE_FIRST_DAY"

    /** All occurrences of [event] in [from]..[to] (inclusive). */
    fun occurrencesInRange(
        event: EventEntity,
        exceptions: List<EventExceptionEntity>,
        from: LocalDate,
        to: LocalDate,
        engine: VietnameseCalendarEngine,
        today: LocalDate = LocalDate.now(),
    ): List<Occurrence> {
        val raw = rawDates(event, from, to, engine, today)
        val byDay = exceptions.associateBy { it.originalEpochDay }
        val result = ArrayList<Occurrence>()
        for (date in raw.distinct()) {
            val ex = byDay[date.toEpochDay()]
            if (ex != null && ex.action == "SKIP") continue
            if (ex != null && ex.action == "OVERRIDE") {
                val moved = ex.overrideEpochDay?.let { LocalDate.ofEpochDay(it) } ?: date
                if (!moved.isBefore(from) && !moved.isAfter(to)) {
                    result += Occurrence(moved, ex.overrideTitle ?: event.title, true, ex.note)
                }
            } else {
                result += Occurrence(date, event.title)
            }
        }
        return result.sortedBy { it.date }
    }

    /** Next occurrence on or after [today], or null when there is none in the next 5 years. */
    fun nextOccurrence(
        event: EventEntity,
        exceptions: List<EventExceptionEntity>,
        today: LocalDate,
        engine: VietnameseCalendarEngine,
    ): Occurrence? =
        occurrencesInRange(event, exceptions, today, today.plusYears(5), engine, today).firstOrNull()

    /** For non-recurring events: the single solar date. For repeating events: first occurrence. */
    fun startDate(event: EventEntity, engine: VietnameseCalendarEngine, today: LocalDate): LocalDate {
        return when (event.calendarType) {
            "LUNAR" -> {
                val y = event.year ?: engine.solarToLunar(today).year
                when (val r = engine.lunarToSolar(LunarDate(event.day, event.month, y, event.isLeapMonth))) {
                    is SolarDateResult.Success -> r.date
                    else -> LocalDate.of(y, 1, 1)
                }
            }
            else -> {
                val y = event.year ?: today.year
                runCatching { LocalDate.of(y, event.month, event.day) }.getOrDefault(LocalDate.of(y, 1, 1))
            }
        }
    }

    private fun rawDates(
        event: EventEntity,
        from: LocalDate,
        to: LocalDate,
        engine: VietnameseCalendarEngine,
        today: LocalDate,
    ): List<LocalDate> {
        val out = ArrayList<LocalDate>()
        // Recurring events start in their first year, or this year when no year is set.
        val start = startDate(event, engine, today)
        when (event.recurrence) {
            "NONE" -> {
                if (!start.isBefore(from) && !start.isAfter(to)) out += start
            }
            "DAILY" -> {
                var d = if (start.isAfter(from)) start else from
                while (!d.isAfter(to) && out.size < 4000) {
                    out += d
                    d = d.plusDays(1)
                }
            }
            "WEEKLY" -> {
                val weeks = if (start.isAfter(from)) 0L else (ChronoUnit.DAYS.between(start, from) + 6) / 7
                var d = start.plusWeeks(weeks)
                while (!d.isAfter(to) && out.size < 2000) {
                    out += d
                    d = d.plusWeeks(1)
                }
            }
            "MONTHLY" -> {
                var n = 0
                var d = start
                while (!d.isAfter(to) && n < 600) {
                    if (!d.isBefore(from)) out += d
                    n++
                    d = start.plusMonths(n.toLong())
                }
            }
            "YEARLY" -> {
                if (event.calendarType == "LUNAR") {
                    val fromLunar = engine.solarToLunar(from)
                    val toLunar = engine.solarToLunar(to)
                    val startLunarYear = event.year
                    var ly = maxOf(fromLunar.year - 1, 1900)
                    val endLy = minOf(toLunar.year + 1, 2100)
                    while (ly <= endLy) {
                        val date = lunarOccurrence(event, ly, engine)
                        if (date != null && (startLunarYear == null || ly >= startLunarYear)) {
                            if (!date.isBefore(from) && !date.isAfter(to)) out += date
                        }
                        ly++
                    }
                } else {
                    val firstYear = maxOf(from.year - 1, event.year ?: from.year)
                    for (y in firstYear..to.year + 1) {
                        val date = runCatching { LocalDate.of(y, event.month, event.day) }.getOrNull()
                        if (date != null && (event.year == null || y >= event.year)) {
                            if (!date.isBefore(from) && !date.isAfter(to)) out += date
                        }
                    }
                }
            }
        }
        return out
    }

    /**
     * Solar date of a lunar event in lunar year [lunarYear], or null when the
     * policy skips the occurrence. [event.month] and [event.day] are the
     * original lunar date; [event.isLeapMonth] marks a leap-month event.
     */
    fun lunarOccurrence(
        event: EventEntity,
        lunarYear: Int,
        engine: VietnameseCalendarEngine,
    ): LocalDate? {
        if (lunarYear < engine.supportedYears.first || lunarYear > engine.supportedYears.last) return null
        val leapExists = engine.getLunarMonthInfo(lunarYear, event.month, true) != null
        val useLeap = event.isLeapMonth && leapExists
        if (event.isLeapMonth && !leapExists) {
            // A leap-month event has no date in years without that leap month.
            // USE_LAST_DAY means "use the last day of the regular month" here.
            if (event.invalidDatePolicy != POLICY_USE_LAST_DAY) return null
        }
        val direct = engine.lunarToSolar(LunarDate(event.day, event.month, lunarYear, useLeap))
        if (direct is SolarDateResult.Success) return direct.date

        // Invalid date: day 30 in a 29-day month, or a skipped leap month with day set.
        return when (event.invalidDatePolicy) {
            POLICY_USE_LAST_DAY -> engine.getLunarMonthInfo(lunarYear, event.month, useLeap)?.endDate
            POLICY_USE_FIRST_DAY -> {
                val info = engine.getLunarMonthInfo(lunarYear, event.month, useLeap) ?: return null
                val r = engine.solarToLunar(info.endDate.plusDays(1))
                (engine.lunarToSolar(LunarDate(1, r.month, r.year, r.isLeapMonth)) as? SolarDateResult.Success)?.date
            }
            else -> null
        }
    }
}
