package vn.lichgiadinhviet.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.flow.first
import vn.lichgiadinhviet.app.MainActivity
import vn.lichgiadinhviet.app.data.local.AppDatabase
import vn.lichgiadinhviet.app.data.repository.SettingsRepository
import vn.lichgiadinhviet.app.domain.RecurrenceCalculator
import vn.lichgiadinhviet.app.ui.presentation.CalendarPresenter
import vn.lichgiadinhviet.calendar.LunarDate
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngineImpl
import java.time.LocalDate
import java.time.YearMonth

/** Data bundle shared by all three widget presets. */
data class WidgetData(
    val today: LocalDate,
    val lunar: LunarDate,
    val weekday: String,
    val yearCanChi: String,
    val dayCanChi: String,
    val hoangDao: String,
    val eventsToday: List<String>,
    val monthCells: List<Pair<LocalDate, LunarDate>>,
    val holidayDates: Set<LocalDate>,
    val eventDates: Set<LocalDate>,
    val theme: String,
    val showLunar: Boolean,
    val showHoangDao: Boolean,
    val showEvents: Boolean,
)

private suspend fun loadWidgetData(context: Context): WidgetData {
    val engine = VietnameseCalendarEngineImpl()
    val today = LocalDate.now()
    val settings = runCatching { SettingsRepository(context).settings.first() }.getOrNull()
    val db = AppDatabase.getInstance(context)
    val events = runCatching { db.eventDao().getAllOnce() }.getOrDefault(emptyList())
    val lunar = engine.solarToLunar(today)
    val canChi = engine.getCanChi(today)
    val occMap = CalendarPresenter.occurrencesByDate(events, today, today, engine, today)
    val yearMonth = YearMonth.from(today)
    val first = yearMonth.atDay(1)
    val last = yearMonth.atEndOfMonth()
    val monthOcc = CalendarPresenter.occurrencesByDate(events, first, last, engine, today)
    val cells = (1..last.dayOfMonth).map { d -> first.plusDays((d - 1).toLong()).let { it to engine.solarToLunar(it) } }
    val holidayDates = cells.map { it.first }.filter { CalendarPresenter.holidaysOn(it, engine.solarToLunar(it)).isNotEmpty() }.toSet()
    return WidgetData(
        today = today,
        lunar = lunar,
        weekday = when (today.dayOfWeek.value) {
            1 -> "Thứ Hai"; 2 -> "Thứ Ba"; 3 -> "Thứ Tư"; 4 -> "Thứ Năm"; 5 -> "Thứ Sáu"; 6 -> "Thứ Bảy"; else -> "Chủ Nhật"
        },
        yearCanChi = canChi.year.name,
        dayCanChi = canChi.day.name,
        hoangDao = engine.getHoangDaoHours(today).joinToString(", ") { it.branch },
        eventsToday = occMap[today]?.map { it.second.title } ?: emptyList(),
        monthCells = cells,
        holidayDates = holidayDates,
        eventDates = monthOcc.keys,
        theme = settings?.widgetTheme ?: "heritage",
        showLunar = settings?.widgetShowLunar ?: true,
        showHoangDao = settings?.widgetShowHoangDao ?: true,
        showEvents = settings?.widgetShowEvents ?: true,
    )
}

private data class Palette(val bg: Color, val ink: Color, val accent: Color)

private fun paletteFor(theme: String): Palette =
    if (theme == "minimal") Palette(Color(0xFFFFFFFF), Color(0xFF382B20), Color(0xFF806044))
    else Palette(Color(0xFFE9D7B5), Color(0xFF382B20), Color(0xFFA83C32))

private fun textStyle(color: Color, size: Int, bold: Boolean = false, serif: Boolean = false, align: TextAlign = TextAlign.Start) = TextStyle(
    color = ColorProvider(color),
    fontSize = size.sp,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    fontFamily = if (serif) FontFamily.Serif else FontFamily.SansSerif,
    textAlign = align,
)

@Composable
private fun WidgetContent(layout: String, data: WidgetData) {
    val palette = paletteFor(data.theme)
    GlanceTheme {
        when (layout) {
            "2x2" -> Box(
                GlanceModifier.fillMaxSize().background(palette.bg).clickable(actionStartActivity<MainActivity>()).padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(data.weekday, style = textStyle(palette.accent, 14, bold = true))
                    Text("${data.today.dayOfMonth}", style = textStyle(palette.accent, 44, bold = true, serif = true))
                    if (data.showLunar) {
                        Text(
                            "Âm ${data.lunar.day}/${data.lunar.month}" + (if (data.lunar.isLeapMonth) " nhuận" else ""),
                            style = textStyle(palette.ink, 13),
                        )
                    }
                    Text("Tháng ${data.today.monthValue}/${data.today.year}", style = textStyle(palette.ink, 12))
                }
            }
            "2x4" -> Box(
                GlanceModifier.fillMaxSize().background(palette.bg).clickable(actionStartActivity<MainActivity>()).padding(12.dp),
            ) {
                Row(GlanceModifier.fillMaxWidth()) {
                    Column(GlanceModifier.defaultWeight()) {
                        Text(data.weekday, style = textStyle(palette.accent, 13, bold = true))
                        Text("${data.today.dayOfMonth}/${data.today.monthValue}", style = textStyle(palette.accent, 32, bold = true, serif = true))
                        if (data.showLunar) {
                            Text("Âm ${data.lunar.day}/${data.lunar.month} • ${data.yearCanChi}", style = textStyle(palette.ink, 12))
                        }
                    }
                    Column(GlanceModifier.defaultWeight()) {
                        if (data.showHoangDao) {
                            Text("Giờ hoàng đạo", style = textStyle(palette.accent, 12, bold = true))
                            Text(data.hoangDao, style = textStyle(palette.ink, 12))
                        }
                        if (data.showEvents) {
                            Text(
                                if (data.eventsToday.isEmpty()) "Không có sự kiện hôm nay" else data.eventsToday.take(2).joinToString(" • "),
                                style = textStyle(palette.ink, 12),
                                modifier = GlanceModifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            }
            else -> Box(
                GlanceModifier.fillMaxSize().background(palette.bg).clickable(actionStartActivity<MainActivity>()).padding(10.dp),
            ) {
                Column(GlanceModifier.fillMaxSize()) {
                    Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Tháng ${data.today.monthValue}/${data.today.year}", style = textStyle(palette.accent, 15, bold = true, serif = true), modifier = GlanceModifier.defaultWeight())
                        if (data.showLunar) {
                            Text("Hôm nay ${data.today.dayOfMonth} • Âm ${data.lunar.day}/${data.lunar.month}", style = textStyle(palette.ink, 11))
                        }
                    }
                    Row(GlanceModifier.fillMaxWidth().padding(top = 4.dp)) {
                        listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach {
                            Text(it, style = textStyle(palette.accent, 10, bold = true, align = TextAlign.Center), modifier = GlanceModifier.defaultWeight())
                        }
                    }
                    val yearMonth = YearMonth.from(data.today)
                    val firstOffset = (yearMonth.atDay(1).dayOfWeek.value + 6) % 7
                    val total = firstOffset + data.monthCells.size
                    val rows = (total + 6) / 7
                    Column(GlanceModifier.fillMaxWidth()) {
                        for (r in 0 until rows) {
                            Row(GlanceModifier.fillMaxWidth().padding(vertical = 2.dp)) {
                                for (c in 0 until 7) {
                                    val idx = r * 7 + c - firstOffset
                                    val cell = data.monthCells.getOrNull(idx)
                                    Column(GlanceModifier.defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                                        if (cell != null) {
                                            val (date, lunar) = cell
                                            val isToday = date == data.today
                                            val color = when {
                                                isToday -> palette.accent
                                                date in data.holidayDates -> palette.accent
                                                else -> palette.ink
                                            }
                                            Text(
                                                "${date.dayOfMonth}",
                                                style = textStyle(color, 11, bold = isToday || date in data.holidayDates),
                                                modifier = GlanceModifier.background(
                                                    if (isToday) Color(0xFFD6B66D) else Color.Transparent,
                                                ),
                                            )
                                            if (data.showLunar) {
                                                Text("${lunar.day}", style = textStyle(palette.ink, 8))
                                            }
                                            Text(
                                                when {
                                                    date in data.eventDates -> "•"
                                                    date in data.holidayDates -> "✦"
                                                    else -> " "
                                                },
                                                style = textStyle(palette.accent, 8),
                                            )
                                        } else {
                                            Text(" ", style = textStyle(palette.ink, 11))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (data.showEvents) {
                        Text(
                            if (data.eventsToday.isEmpty()) "Hôm nay: ${data.dayCanChi} • ${data.hoangDao}" else "Hôm nay: " + data.eventsToday.take(2).joinToString(" • "),
                            style = textStyle(palette.ink, 10),
                            modifier = GlanceModifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}

class Widget2x2 : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(androidx.compose.ui.unit.DpSize(110.dp, 110.dp), androidx.compose.ui.unit.DpSize(180.dp, 110.dp), androidx.compose.ui.unit.DpSize(250.dp, 250.dp)))
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = runCatching { loadWidgetData(context) }.getOrNull()
        provideContent {
            if (data != null) WidgetContent("2x2", data)
            else Text("Lịch Gia Đình Việt", style = TextStyle(color = ColorProvider(Color(0xFF382B20)), fontSize = 14.sp))
        }
    }
}

class Widget2x4 : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(androidx.compose.ui.unit.DpSize(250.dp, 110.dp), androidx.compose.ui.unit.DpSize(320.dp, 110.dp), androidx.compose.ui.unit.DpSize(400.dp, 160.dp)))
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = runCatching { loadWidgetData(context) }.getOrNull()
        provideContent {
            if (data != null) WidgetContent("2x4", data)
            else Text("Lịch Gia Đình Việt", style = TextStyle(color = ColorProvider(Color(0xFF382B20)), fontSize = 14.sp))
        }
    }
}

class Widget4x4 : GlanceAppWidget() {
    override val sizeMode: SizeMode = SizeMode.Responsive(setOf(androidx.compose.ui.unit.DpSize(250.dp, 250.dp), androidx.compose.ui.unit.DpSize(320.dp, 320.dp), androidx.compose.ui.unit.DpSize(420.dp, 520.dp)))
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val data = runCatching { loadWidgetData(context) }.getOrNull()
        provideContent {
            if (data != null) WidgetContent("4x4", data)
            else Text("Lịch Gia Đình Việt", style = TextStyle(color = ColorProvider(Color(0xFF382B20)), fontSize = 14.sp))
        }
    }
}

class Widget2x2Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = Widget2x2()
}

class Widget2x4Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = Widget2x4()
}

class Widget4x4Receiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = Widget4x4()
}
