package vn.lichgiadinhviet.app.domain

import vn.lichgiadinhviet.app.data.local.FamilyMemberEntity
import vn.lichgiadinhviet.calendar.LunarDate
import vn.lichgiadinhviet.calendar.SolarDateResult
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngine
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Information about the next giỗ (death anniversary) or birthday. */
data class NextAnniversary(
    val solarDate: LocalDate,
    val lunarDate: LunarDate?,
    val daysLeft: Long,
)

object MemorialCalculator {
    /** Converts a stored family date (lunar or solar, month/day + optional year) to a solar date. */
    fun toSolar(
        calendarType: String?,
        day: Int?,
        month: Int?,
        year: Int?,
        isLeap: Boolean,
        engine: VietnameseCalendarEngine,
        fallbackYear: Int = LocalDate.now().year,
    ): LocalDate? {
        if (day == null || month == null) return null
        return if (calendarType == "LUNAR") {
            val r = engine.lunarToSolar(LunarDate(day, month, year ?: fallbackYear, isLeap))
            (r as? SolarDateResult.Success)?.date
        } else {
            runCatching { LocalDate.of(year ?: fallbackYear, month, day) }.getOrNull()
        }
    }

    /**
     * Next anniversary on or after [today]. Lunar anniversaries are recalculated
     * for each lunar year; a lunar day 30 in a 29-day month falls back to the
     * last day of that month only when [policyLastDay] is true, otherwise the
     * year is skipped.
     */
    fun nextAnniversary(
        calendarType: String?,
        day: Int?,
        month: Int?,
        isLeap: Boolean,
        engine: VietnameseCalendarEngine,
        today: LocalDate,
        policyLastDay: Boolean = true,
    ): NextAnniversary? {
        if (day == null || month == null) return null
        if (calendarType == "LUNAR") {
            val startLunarYear = engine.solarToLunar(today).year
            for (ly in startLunarYear..minOf(startLunarYear + 3, engine.supportedYears.last)) {
                val leapExists = engine.getLunarMonthInfo(ly, month, true) != null
                val useLeap = isLeap && leapExists
                if (isLeap && !leapExists) continue
                var result = engine.lunarToSolar(LunarDate(day, month, ly, useLeap))
                var date = (result as? SolarDateResult.Success)?.date
                if (date == null && policyLastDay) {
                    date = engine.getLunarMonthInfo(ly, month, useLeap)?.endDate
                }
                if (date != null && !date.isBefore(today)) {
                    val lunar = engine.solarToLunar(date)
                    return NextAnniversary(date, lunar, ChronoUnit.DAYS.between(today, date))
                }
            }
            return null
        } else {
            for (y in today.year..today.year + 1) {
                val date = runCatching { LocalDate.of(y, month, day) }.getOrNull() ?: continue
                if (!date.isBefore(today)) {
                    return NextAnniversary(date, engine.solarToLunar(date), ChronoUnit.DAYS.between(today, date))
                }
            }
            return null
        }
    }

    fun displayDate(
        calendarType: String?,
        day: Int?,
        month: Int?,
        year: Int?,
        isLeap: Boolean,
        engine: VietnameseCalendarEngine,
    ): String {
        if (day == null || month == null) return "Chưa có"
        return if (calendarType == "LUNAR") {
            buildString {
                append("$day/$month")
                if (isLeap) append(" nhuận")
                if (year != null) append("/$year")
                append(" âm lịch")
                val solar = toSolar(calendarType, day, month, year, isLeap, engine)
                if (solar != null) append(" (${solar.dayOfMonth}/${solar.monthValue}/${solar.year} dương)")
            }
        } else {
            buildString {
                append("$day/$month")
                if (year != null) append("/$year")
                append(" dương lịch")
            }
        }
    }

    fun memberBirthdayThisYear(member: FamilyMemberEntity, engine: VietnameseCalendarEngine, today: LocalDate): NextAnniversary? {
        if (!member.hasBirth) return null
        return nextAnniversary(member.birthCalendarType, member.birthDay, member.birthMonth, member.birthIsLeap, engine, today)
    }

    fun memberMemorialNext(member: FamilyMemberEntity, engine: VietnameseCalendarEngine, today: LocalDate): NextAnniversary? {
        if (!member.hasDeath) return null
        return nextAnniversary(member.deathCalendarType, member.deathDay, member.deathMonth, member.deathIsLeap, engine, today)
    }
}
