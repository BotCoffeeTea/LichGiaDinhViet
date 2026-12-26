package vn.lichgiadinhviet.app.ui.presentation

import vn.lichgiadinhviet.app.data.local.EventWithDetails
import vn.lichgiadinhviet.app.data.local.FamilyMemberEntity
import vn.lichgiadinhviet.app.domain.MemorialCalculator
import vn.lichgiadinhviet.app.domain.Occurrence
import vn.lichgiadinhviet.app.domain.RecurrenceCalculator
import vn.lichgiadinhviet.calendar.CanChiInfo
import vn.lichgiadinhviet.calendar.HoangDaoHour
import vn.lichgiadinhviet.calendar.LunarDate
import vn.lichgiadinhviet.calendar.SolarTermInfo
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngine
import vn.lichgiadinhviet.calendar.VietnameseHolidays
import java.time.LocalDate
import java.time.YearMonth

/** A single cell of the month grid. */
data class DayCell(
    val date: LocalDate,
    val lunar: LunarDate,
    val inMonth: Boolean,
    val isToday: Boolean,
    val holidays: List<String>,
    val isPublicHoliday: Boolean,
    val events: List<String>,
    val isFirstLunarDay: Boolean,
    val isFullMoon: Boolean,
)

/** Full information shown on the day detail screen. */
data class DayInfo(
    val date: LocalDate,
    val lunar: LunarDate,
    val canChi: CanChiInfo,
    val solarTermsStarting: SolarTermInfo?,
    val currentTerm: SolarTermInfo?,
    val holidays: List<String>,
    val publicHoliday: Boolean,
    val events: List<Occurrence>,
    val hoangDaoHours: List<HoangDaoHour>,
    val hacDaoHours: List<HoangDaoHour>,
    val isFirstLunarDay: Boolean,
    val isFullMoon: Boolean,
    val memorials: List<String>,
    val birthdays: List<String>,
)

/** Pure presentation logic for the calendar. No Compose or Android classes here. */
object CalendarPresenter {

    fun holidaysOn(date: LocalDate, lunar: LunarDate): List<Pair<String, Boolean>> {
        val list = mutableListOf<Pair<String, Boolean>>()
        list += VietnameseHolidays.solarHolidays(date)
        for (h in VietnameseHolidays.LUNAR_HOLIDAYS) {
            if (h.day == lunar.day && h.month == lunar.month && !lunar.isLeapMonth) {
                list += h.name to h.isPublic
            }
        }
        // Giao thừa: last day of the lunar year
        if (lunar.month == 12 && lunar.day == lunar.monthLength && !lunar.isLeapMonth) {
            list += VietnameseHolidays.TET_EVE_NAME to false
        }
        return list
    }

    /** All occurrences of all events in [from]..[to], grouped by solar date. */
    fun occurrencesByDate(
        events: List<EventWithDetails>,
        from: LocalDate,
        to: LocalDate,
        engine: VietnameseCalendarEngine,
        today: LocalDate,
    ): Map<LocalDate, List<Pair<EventWithDetails, Occurrence>>> {
        val map = HashMap<LocalDate, MutableList<Pair<EventWithDetails, Occurrence>>>()
        for (item in events) {
            val list = RecurrenceCalculator.occurrencesInRange(item.event, item.exceptions, from, to, engine, today)
            for (occ in list) {
                map.getOrPut(occ.date) { mutableListOf() } += item to occ
            }
        }
        return map
    }

    fun monthCells(
        yearMonth: YearMonth,
        today: LocalDate,
        events: List<EventWithDetails>,
        engine: VietnameseCalendarEngine,
    ): List<DayCell> {
        val first = yearMonth.atDay(1)
        val last = yearMonth.atEndOfMonth()
        // Monday-first grid
        val gridStart = first.minusDays(((first.dayOfWeek.value + 6) % 7).toLong())
        val gridEnd = gridStart.plusDays(41)
        val occMap = occurrencesByDate(events, gridStart, gridEnd, engine, today)
        val cells = ArrayList<DayCell>(42)
        var d = gridStart
        while (!d.isAfter(gridEnd)) {
            val lunar = engine.solarToLunar(d)
            val hol = holidaysOn(d, lunar)
            cells += DayCell(
                date = d,
                lunar = lunar,
                inMonth = !d.isBefore(first) && !d.isAfter(last),
                isToday = d == today,
                holidays = hol.map { it.first },
                isPublicHoliday = hol.any { it.second },
                events = occMap[d]?.map { it.second.title } ?: emptyList(),
                isFirstLunarDay = lunar.day == 1,
                isFullMoon = lunar.day == 15,
            )
            d = d.plusDays(1)
        }
        return cells
    }

    fun dayInfo(
        date: LocalDate,
        events: List<EventWithDetails>,
        members: List<FamilyMemberEntity>,
        engine: VietnameseCalendarEngine,
        today: LocalDate,
    ): DayInfo {
        val lunar = engine.solarToLunar(date)
        val hol = holidaysOn(date, lunar)
        val occ = occurrencesByDate(events, date, date, engine, today)[date]?.map { it.second } ?: emptyList()
        val terms = engine.getSolarTermsInYear(date.year)
        val starting = terms.firstOrNull { it.date == date }
        val current = terms.lastOrNull { !it.date.isAfter(date) } ?: terms.lastOrNull()
        val memorials = members.filter { it.hasDeath }.mapNotNull { m ->
            val next = MemorialCalculator.memberMemorialNext(m, engine, today) ?: return@mapNotNull null
            if (next.solarDate == date) m.fullName else null
        }
        val birthdays = members.filter { it.hasBirth }.mapNotNull { m ->
            val next = MemorialCalculator.memberBirthdayThisYear(m, engine, today) ?: return@mapNotNull null
            if (next.solarDate == date) m.fullName else null
        }
        return DayInfo(
            date = date,
            lunar = lunar,
            canChi = engine.getCanChi(date),
            solarTermsStarting = starting,
            currentTerm = current,
            holidays = hol.map { it.first },
            publicHoliday = hol.any { it.second },
            events = occ,
            hoangDaoHours = engine.getHoangDaoHours(date),
            hacDaoHours = engine.getHacDaoHours(date),
            isFirstLunarDay = lunar.day == 1,
            isFullMoon = lunar.day == 15,
            memorials = memorials,
            birthdays = birthdays,
        )
    }

    /** Next significant days from family members: giỗ and birthday with countdown. */
    fun upcomingFamilyDays(members: List<FamilyMemberEntity>, engine: VietnameseCalendarEngine, today: LocalDate): List<Pair<String, vn.lichgiadinhviet.app.domain.NextAnniversary>> {
        val list = mutableListOf<Pair<String, vn.lichgiadinhviet.app.domain.NextAnniversary>>()
        for (m in members) {
            MemorialCalculator.memberMemorialNext(m, engine, today)?.let { list += "Giỗ ${m.fullName}" to it }
            MemorialCalculator.memberBirthdayThisYear(m, engine, today)?.let { list += "Sinh nhật ${m.fullName}" to it }
        }
        return list.sortedBy { it.second.solarDate }
    }
}
