package vn.lichgiadinhviet.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import vn.lichgiadinhviet.app.data.repository.AppSettings
import vn.lichgiadinhviet.app.ui.AppViewModel
import vn.lichgiadinhviet.app.ui.VietnameseText
import vn.lichgiadinhviet.app.ui.components.EmptyState
import vn.lichgiadinhviet.app.ui.components.InfoRow
import vn.lichgiadinhviet.app.ui.components.SectionCard
import vn.lichgiadinhviet.app.ui.components.Tag
import vn.lichgiadinhviet.app.ui.presentation.CalendarPresenter
import vn.lichgiadinhviet.app.ui.presentation.DayInfo
import vn.lichgiadinhviet.app.ui.theme.Spacing
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private enum class CalendarViewMode(val label: String) { DAY("Ngày"), WEEK("Tuần"), MONTH("Tháng") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onOpenDay: (LocalDate) -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateSafe()
    val events by viewModel.events.collectAsStateSafe()
    val members by viewModel.members.collectAsStateSafe()
    val engine = viewModel.engine
    val today = remember { LocalDate.now() }
    var selected by rememberSaveable { mutableStateOf(today.toString()) }
    var monthText by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) }
    var mode by rememberSaveable { mutableStateOf(CalendarViewMode.MONTH) }
    val selectedDate = LocalDate.parse(selected)
    val yearMonth = YearMonth.parse(monthText)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lịch Gia Đình Việt", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            androidx.compose.material3.ExtendedFloatingActionButton(
                onClick = { onAddEvent(selectedDate) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Thêm sự kiện") },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    when (mode) {
                        CalendarViewMode.MONTH -> {
                            val prev = yearMonth.minusMonths(1)
                            monthText = prev.toString()
                            selected = prev.atDay(1).toString()
                        }
                        CalendarViewMode.WEEK -> {
                            selected = selectedDate.minusWeeks(1).toString()
                            monthText = YearMonth.from(selectedDate.minusWeeks(1)).toString()
                        }
                        CalendarViewMode.DAY -> {
                            selected = selectedDate.minusDays(1).toString()
                            monthText = YearMonth.from(selectedDate.minusDays(1)).toString()
                        }
                    }
                }) { Icon(Icons.Default.ChevronLeft, contentDescription = "Trước") }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (mode == CalendarViewMode.MONTH) "Tháng ${yearMonth.monthValue} / ${yearMonth.year}"
                        else if (mode == CalendarViewMode.DAY) "${selectedDate.dayOfMonth}/${selectedDate.monthValue}/${selectedDate.year}"
                        else "Tuần ${selectedDate.minusDays(((selectedDate.dayOfWeek.value + 6) % 7).toLong()).let { "${it.dayOfMonth}/${it.monthValue}" }}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (mode != CalendarViewMode.MONTH) {
                        val lunar = engine.solarToLunar(selectedDate)
                        Text(VietnameseText.formatLunar(lunar), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = {
                    when (mode) {
                        CalendarViewMode.MONTH -> {
                            val next = yearMonth.plusMonths(1)
                            monthText = next.toString()
                            selected = next.atDay(1).toString()
                        }
                        CalendarViewMode.WEEK -> {
                            selected = selectedDate.plusWeeks(1).toString()
                            monthText = YearMonth.from(selectedDate.plusWeeks(1)).toString()
                        }
                        CalendarViewMode.DAY -> {
                            selected = selectedDate.plusDays(1).toString()
                            monthText = YearMonth.from(selectedDate.plusDays(1)).toString()
                        }
                    }
                }) { Icon(Icons.Default.ChevronRight, contentDescription = "Sau") }
                IconButton(onClick = {
                    selected = today.toString()
                    monthText = YearMonth.from(today).toString()
                }) { Icon(Icons.Default.Today, contentDescription = "Hôm nay") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                CalendarViewMode.entries.forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = { mode = m },
                        label = { Text(m.label) },
                    )
                }
                Spacer(Modifier.weight(1f))
                Tag("Âm lịch Việt Nam")
            }

            when (mode) {
                CalendarViewMode.MONTH -> {
                    MonthGrid(
                        yearMonth = yearMonth,
                        selected = selectedDate,
                        today = today,
                        viewModel = viewModel,
                        settings = settings,
                        events = events,
                        onSelect = { selected = it.toString() },
                        onOpen = onOpenDay,
                    )
                    val info = CalendarPresenter.dayInfo(selectedDate, events, members, engine, today)
                    SelectedDaySummary(info, settings) { onOpenDay(selectedDate) }
                }
                CalendarViewMode.WEEK -> {
                    val monday = selectedDate.minusDays(((selectedDate.dayOfWeek.value + 6) % 7).toLong())
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (i in 0 until 7) {
                            val d = monday.plusDays(i.toLong())
                            val lunar = engine.solarToLunar(d)
                            val isSel = d == selectedDate
                            Column(
                                Modifier.weight(1f)
                                    .background(
                                        if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                        MaterialTheme.shapes.small,
                                    )
                                    .border(
                                        width = if (d == today) 1.5.dp else 0.dp,
                                        color = if (d == today) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = MaterialTheme.shapes.small,
                                    )
                                    .clickable { selected = d.toString() }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(VietnameseText.shortWeekday(d.dayOfWeek), style = MaterialTheme.typography.labelSmall)
                                Text("${d.dayOfMonth}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${lunar.day}/${lunar.month}", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    val monday2 = selectedDate.minusDays(((selectedDate.dayOfWeek.value + 6) % 7).toLong())
                    val weekEvents = CalendarPresenter.occurrencesByDate(events, monday2, monday2.plusDays(6), engine, today)
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        items(7) { i ->
                            val d = monday2.plusDays(i.toLong())
                            val info = CalendarPresenter.dayInfo(d, events, members, engine, today)
                            WeekDayRow(info, settings, weekEvents[d]?.size ?: 0) { onOpenDay(d) }
                        }
                    }
                }
                CalendarViewMode.DAY -> {
                    val info = CalendarPresenter.dayInfo(selectedDate, events, members, engine, today)
                    DayDetailContent(info, settings, onAddEvent = { onAddEvent(selectedDate) })
                }
            }
        }
    }
}

@Composable
private fun MonthGrid(
    yearMonth: YearMonth,
    selected: LocalDate,
    today: LocalDate,
    viewModel: AppViewModel,
    settings: AppSettings,
    events: List<vn.lichgiadinhviet.app.data.local.EventWithDetails>,
    onSelect: (LocalDate) -> Unit,
    onOpen: (LocalDate) -> Unit,
) {
    val cells = remember(yearMonth, events, today, settings.showHolidays, settings.showLunar) {
        CalendarPresenter.monthCells(yearMonth, today, events, viewModel.engine)
    }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach { label ->
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (label == "CN") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(Spacing.xs))
        val rows = cells.chunked(7)
        for (row in rows) {
            Row(Modifier.fillMaxWidth()) {
                for (cell in row) {
                    val isSelected = cell.date == selected
                    Column(
                        modifier = Modifier.weight(1f).aspectRatio(0.82f).padding(2.dp)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    cell.date == today -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                MaterialTheme.shapes.small,
                            )
                            .clickable { onSelect(cell.date) }
                            .padding(vertical = 3.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            "${cell.date.dayOfMonth}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                cell.isPublicHoliday -> MaterialTheme.colorScheme.primary
                                cell.inMonth -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.outline
                            },
                        )
                        if (settings.showLunar) {
                            Text(
                                when {
                                    cell.isFirstLunarDay -> "${cell.lunar.month}/${if (cell.lunar.isLeapMonth) "N" else ""}"
                                    cell.isFullMoon -> "Rằm"
                                    else -> "${cell.lunar.day}/${cell.lunar.month}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                maxLines = 1,
                                color = when {
                                    cell.isFullMoon || cell.isFirstLunarDay -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                        if (cell.holidays.isNotEmpty()) {
                            Text(cell.holidays.first(), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.primary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat((cell.events.size).coerceAtMost(3)) {
                                Box(Modifier.size(4.dp).background(MaterialTheme.colorScheme.secondary, CircleShape))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDaySummary(info: DayInfo, settings: AppSettings, onOpen: () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${VietnameseText.weekday(info.date)}, ${info.date.dayOfMonth}/${info.date.monthValue}/${info.date.year}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            FilledTonalButton(onClick = onOpen) { Text("Chi tiết ngày") }
        }
        if (settings.showLunar) {
            Text(VietnameseText.formatLunar(info.lunar) + " • " + info.canChi.day.name + " (" + info.canChi.year.name + ")", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val lines = buildList {
            addAll(info.holidays)
            info.events.forEach { add(it.title) }
            info.memorials.forEach { add("Giỗ $it") }
            info.birthdays.forEach { add("Sinh nhật $it") }
        }
        if (lines.isEmpty()) {
            Text("Không có sự kiện", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            lines.take(3).forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
            if (lines.size > 3) Text("… và ${lines.size - 3} mục khác", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun WeekDayRow(info: DayInfo, settings: AppSettings, eventCount: Int, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.padding(end = Spacing.md)) {
            Text(VietnameseText.weekday(info.date), style = MaterialTheme.typography.labelMedium)
            Text("${info.date.dayOfMonth}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            if (settings.showLunar) Text("Âm: ${info.lunar.day}/${info.lunar.month}" + if (info.lunar.isLeapMonth) " nhuận" else "", style = MaterialTheme.typography.bodyMedium)
            if (info.holidays.isNotEmpty()) Text(info.holidays.joinToString(", "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            if (eventCount > 0) Text("$eventCount sự kiện", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailScreen(dateText: String, onBack: () -> Unit, onAddEvent: (LocalDate) -> Unit, viewModel: AppViewModel = hiltViewModel()) {
    val date = remember { LocalDate.parse(dateText) }
    val settings by viewModel.settings.collectAsStateSafe()
    val events by viewModel.events.collectAsStateSafe()
    val members by viewModel.members.collectAsStateSafe()
    val info = remember(date, events, members, settings) {
        CalendarPresenter.dayInfo(date, events, members, viewModel.engine, LocalDate.now())
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chi tiết ngày", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            DayDetailContent(info, settings, onAddEvent = { onAddEvent(date) })
        }
    }
}

@Composable
fun DayDetailContent(info: DayInfo, settings: AppSettings, onAddEvent: () -> Unit) {
    SectionCard(title = "${VietnameseText.weekday(info.date)}, ${info.date.dayOfMonth}/${info.date.monthValue}/${info.date.year}") {
        Column {
            if (settings.showLunar) {
                Text(
                    "${info.lunar.day}",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    "tháng ${info.lunar.month}${if (info.lunar.isLeapMonth) " nhuận" else ""} năm ${info.canChi.year.chi} (${info.canChi.year.name}) • ${info.lunar.monthLength} ngày",
                    style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(Modifier.height(Spacing.xs))
            }
            if (info.holidays.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    info.holidays.forEach { Tag(if (info.publicHoliday) "🇻🇳 $it" else it) }
                }
                Spacer(Modifier.height(Spacing.xs))
            }
            val marks = buildList {
                if (info.isFirstLunarDay) add("Mùng 1")
                if (info.isFullMoon) add("Ngày Rằm")
                if (info.lunar.monthLength == 29 || info.lunar.monthLength == 30) add("Tháng ${info.lunar.monthLength} ngày")
            }
            if (marks.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) { marks.forEach { Tag(it) } }
            }
        }
    }

    if (settings.showCanChi) {
        SectionCard(title = "Can Chi") {
            Column {
                InfoRow("Ngày", info.canChi.day.name)
                InfoRow("Tháng", info.canChi.month.name)
                InfoRow("Năm", info.canChi.year.name)
                InfoRow("Con giáp", info.canChi.zodiac)
            }
        }
    }

    if (settings.showSolarTerms) {
        SectionCard(title = "Tiết khí") {
            Column {
                info.currentTerm?.let { InfoRow("Đang trong tiết", "${it.name} (từ ${it.date.dayOfMonth}/${it.date.monthValue})") }
                info.solarTermsStarting?.let { InfoRow("Hôm nay bắt đầu tiết", "${it.name} (${it.longitude}°)") }
                if (info.currentTerm == null && info.solarTermsStarting == null) Text("Không có tiết khí", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    if (settings.showHoangDao) {
        SectionCard(title = "Giờ hoàng đạo") {
            Column {
                Text(info.hoangDaoHours.joinToString("  •  ") { it.label }, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(Spacing.xs))
                Text("Giờ hắc đạo: " + info.hacDaoHours.joinToString(", ") { it.branch }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Theo bảng truyền thống, không phải dữ liệu thiên văn.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }

    if (settings.showEvents) {
        SectionCard(title = "Sự kiện trong ngày") {
            Column {
                if (info.events.isEmpty() && info.memorials.isEmpty() && info.birthdays.isEmpty()) {
                    Text("Chưa có sự kiện", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                info.events.forEach { occ ->
                    Text("• ${occ.title}" + if (occ.isOverride) " (đã điều chỉnh)" else "", style = MaterialTheme.typography.bodyLarge)
                    if (occ.note.isNotBlank()) Text("  ${occ.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                info.memorials.forEach { Text("🕯️ Giỗ $it", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary) }
                info.birthdays.forEach { Text("🎂 Sinh nhật $it", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary) }
                Spacer(Modifier.height(Spacing.sm))
                FilledTonalButton(onClick = onAddEvent) { Text("Thêm sự kiện ngày này") }
            }
        }
    }
}
