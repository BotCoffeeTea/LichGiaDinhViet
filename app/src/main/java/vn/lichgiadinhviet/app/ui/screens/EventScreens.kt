package vn.lichgiadinhviet.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import vn.lichgiadinhviet.app.data.local.EventEntity
import vn.lichgiadinhviet.app.data.local.EventExceptionEntity
import vn.lichgiadinhviet.app.data.local.EventWithDetails
import vn.lichgiadinhviet.app.data.local.ReminderEntity
import vn.lichgiadinhviet.app.domain.RecurrenceCalculator
import vn.lichgiadinhviet.app.ui.AppViewModel
import vn.lichgiadinhviet.app.ui.VietnameseText
import vn.lichgiadinhviet.app.ui.components.EmptyState
import vn.lichgiadinhviet.app.ui.components.SectionCard
import vn.lichgiadinhviet.app.ui.components.Tag
import vn.lichgiadinhviet.app.ui.theme.Spacing
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    onEditEvent: (String) -> Unit,
    onAddEvent: () -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val events by viewModel.events.collectAsStateSafe()
    val categories by viewModel.categories.collectAsStateSafe()
    val engine = viewModel.engine
    val today = remember { LocalDate.now() }
    var query by rememberSaveable { mutableStateOf("") }
    var categoryFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var sortByDate by rememberSaveable { mutableStateOf(true) }

    val withNext = remember(events, today) {
        events.map { item ->
            item to RecurrenceCalculator.nextOccurrence(item.event, item.exceptions, today, engine)
        }
    }
    val filtered = withNext
        .filter { (item, _) -> categoryFilter == null || item.event.categoryId == categoryFilter }
        .filter { (item, _) ->
            query.isBlank() || item.event.title.contains(query, ignoreCase = true) || item.event.notes.contains(query, ignoreCase = true)
        }
        .let { list ->
            if (sortByDate) list.sortedWith(compareBy({ it.second?.date ?: LocalDate.MAX }, { it.first.event.title }))
            else list.sortedBy { it.first.event.title }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sự kiện gia đình", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = { sortByDate = !sortByDate }) {
                        Text(if (sortByDate) "Ngày ↑" else "Tên ↑", style = MaterialTheme.typography.labelMedium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            androidx.compose.material3.ExtendedFloatingActionButton(
                onClick = onAddEvent,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Thêm sự kiện") },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(horizontal = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Tìm sự kiện") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                FilterChip(selected = categoryFilter == null, onClick = { categoryFilter = null }, label = { Text("Tất cả") })
                categories.forEach { c ->
                    FilterChip(
                        selected = categoryFilter == c.id,
                        onClick = { categoryFilter = if (categoryFilter == c.id) null else c.id },
                        label = { Text("${c.icon} ${c.name}") },
                    )
                }
            }
            if (filtered.isEmpty()) {
                EmptyState("Chưa có sự kiện phù hợp. Nhấn “Thêm sự kiện” để tạo ngày giỗ, sinh nhật hoặc nhắc việc.")
            } else {
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    items(filtered.size) { index ->
                        val (item, next) = filtered[index]
                        EventListCard(item = item, nextDate = next?.date, onClick = { onEditEvent(item.event.id) })
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun EventListCard(item: EventWithDetails, nextDate: LocalDate?, onClick: () -> Unit) {
    val e = item.event
    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(Spacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.category?.icon ?: "📅", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.padding(start = Spacing.sm))
                Column(Modifier.weight(1f)) {
                    Text(e.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${VietnameseText.eventDateLabel(e)} • ${VietnameseText.recurrenceLabel(e.recurrence)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (nextDate != null) {
                Spacer(Modifier.height(Spacing.xs))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag("Kế tiếp: ${nextDate.dayOfMonth}/${nextDate.monthValue}/${nextDate.year}")
                    if (item.reminders.isNotEmpty()) {
                        Text(
                            "  Nhắc trước: " + item.reminders.sortedBy { it.offsetDays }.joinToString(", ") {
                                if (it.offsetDays == 0) "Đúng ngày" else "${it.offsetDays} ngày"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditScreen(
    eventId: String?,
    initialDateText: String?,
    onBack: () -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val engine = viewModel.engine
    val settings by viewModel.settings.collectAsStateSafe()
    val categories by viewModel.categories.collectAsStateSafe()
    val members by viewModel.members.collectAsStateSafe()
    val scope = rememberCoroutineScope()
    val isNew = eventId == null || eventId == "new"
    val loaded = remember { mutableStateOf<EventWithDetails?>(null) }
    val initial = remember { mutableStateOf(LocalDate.parse(initialDateText ?: LocalDate.now().toString())) }

    var title by rememberSaveable { mutableStateOf("") }
    var categoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var calendarType by rememberSaveable { mutableStateOf("LUNAR") }
    var day by rememberSaveable { mutableStateOf("") }
    var month by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf("") }
    var isLeap by rememberSaveable { mutableStateOf(false) }
    var recurrence by rememberSaveable { mutableStateOf("YEARLY") }
    var policy by rememberSaveable { mutableStateOf(RecurrenceCalculator.POLICY_SKIP) }
    var notes by rememberSaveable { mutableStateOf("") }
    var memberId by rememberSaveable { mutableStateOf<String?>(null) }
    var offsets by rememberSaveable { mutableStateOf(listOf(0, 1)) }
    var hour by rememberSaveable { mutableStateOf(settings.defaultReminderHour.toString()) }
    var minute by rememberSaveable { mutableStateOf(settings.defaultReminderMinute.toString()) }
    var loadedOnce by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableStateOf(0) }

    if (!isNew && !loadedOnce) {
        androidx.compose.runtime.LaunchedEffect(eventId, reloadTick) {
            val item = viewModel.getEvent(eventId!!)
            if (item != null) {
                loaded.value = item
                val e = item.event
                title = e.title
                categoryId = e.categoryId
                calendarType = e.calendarType
                day = e.day.toString()
                month = e.month.toString()
                year = e.year?.toString() ?: ""
                isLeap = e.isLeapMonth
                recurrence = e.recurrence
                policy = e.invalidDatePolicy
                notes = e.notes
                memberId = e.memberId
                val r = item.reminders.firstOrNull()
                if (r != null) {
                    offsets = item.reminders.map { it.offsetDays }.distinct().sorted()
                    hour = r.hour.toString()
                    minute = r.minute.toString()
                }
                loadedOnce = true
            }
        }
    }

    if (isNew && day.isEmpty()) {
        val lunar = engine.solarToLunar(initial.value)
        day = lunar.day.toString()
        month = lunar.month.toString()
        year = ""
    }
    if (isNew && categoryId == null && categories.isNotEmpty()) {
        categoryId = categories.firstOrNull { it.id == "cat_sinhnhat" }?.id ?: categories.first().id
    }

    val previewEvent = buildEvent(
        id = eventId.takeIf { !isNew } ?: "preview",
        title = title.ifBlank { "(chưa có tên)" },
        categoryId = categoryId, calendarType = calendarType,
        day = day.toIntOrNull() ?: 1, month = month.toIntOrNull() ?: 1,
        year = year.toIntOrNull(), isLeap = isLeap, recurrence = recurrence,
        policy = policy, notes = notes, memberId = memberId,
        created = loaded.value?.event?.createdAt ?: System.currentTimeMillis(),
    )
    val existingExceptions = loaded.value?.exceptions ?: emptyList()
    val previewOccurrences = remember(previewEvent, engine, reloadTick) {
        RecurrenceCalculator.occurrencesInRange(
            previewEvent, existingExceptions, LocalDate.now(), LocalDate.now().plusYears(3), engine,
        ).take(5)
    }
    val invalidInput = title.isBlank() ||
        (day.toIntOrNull() ?: 0) !in 1..30 || (month.toIntOrNull() ?: 0) !in 1..12 ||
        (calendarType == "LUNAR" && (year.toIntOrNull() ?: 1) !in 1900..2100) ||
        (calendarType == "SOLAR" && (day.toIntOrNull() ?: 99) > 31)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Thêm sự kiện" else "Sửa sự kiện", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") } },
                actions = {
                    if (!isNew) {
                        IconButton(onClick = { showDelete = true }) { Icon(Icons.Default.Delete, contentDescription = "Xóa") }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            SectionCard(title = "Thông tin sự kiện") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tên sự kiện *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Text("Nhóm", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        categories.forEach { c ->
                            FilterChip(selected = categoryId == c.id, onClick = { categoryId = c.id }, label = { Text("${c.icon} ${c.name}") })
                        }
                    }
                }
            }

            SectionCard(title = "Ngày") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        FilterChip(selected = calendarType == "LUNAR", onClick = { calendarType = "LUNAR" }, label = { Text("Âm lịch") })
                        FilterChip(selected = calendarType == "SOLAR", onClick = { calendarType = "SOLAR" }, label = { Text("Dương lịch") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        OutlinedTextField(value = day, onValueChange = { day = it.filter(Char::isDigit).take(2) }, label = { Text("Ngày") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = month, onValueChange = { month = it.filter(Char::isDigit).take(2) }, label = { Text("Tháng") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = year, onValueChange = { year = it.filter(Char::isDigit).take(4) }, label = { Text(if (calendarType == "LUNAR") "Năm âm *" else "Năm (tùy chọn)") }, modifier = Modifier.weight(1.3f), singleLine = true)
                    }
                    if (calendarType == "LUNAR") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(selected = isLeap, onClick = { isLeap = !isLeap }, label = { Text("Tháng nhuận") })
                        }
                    }
                    if (calendarType == "LUNAR" && (day.toIntOrNull() ?: 1) == 30) {
                        Text("Ngày 30 có thể không tồn tại trong tháng thiếu (29 ngày). Chọn cách xử lý:", style = MaterialTheme.typography.bodySmall)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                            listOf(
                                RecurrenceCalculator.POLICY_SKIP,
                                RecurrenceCalculator.POLICY_USE_LAST_DAY,
                                RecurrenceCalculator.POLICY_USE_FIRST_DAY,
                            ).forEach { p ->
                                FilterChip(selected = policy == p, onClick = { policy = p }, label = { Text(VietnameseText.policyLabel(p)) })
                            }
                        }
                    }
                }
            }

            SectionCard(title = "Lặp lại") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        listOf("NONE", "DAILY", "WEEKLY", "MONTHLY", "YEARLY").forEach { r ->
                            FilterChip(selected = recurrence == r, onClick = { recurrence = r }, label = { Text(VietnameseText.recurrenceLabel(r)) })
                        }
                    }
                    if (calendarType == "LUNAR" && recurrence == "YEARLY") {
                        Text("Ngày âm được tính lại theo từng năm âm lịch, không cộng 365 ngày. Tháng nhuận được xử lý riêng.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            SectionCard(title = "Nhắc nhở") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        listOf(0, 1, 3, 7).forEach { off ->
                            FilterChip(
                                selected = off in offsets,
                                onClick = { offsets = if (off in offsets) offsets - off else offsets + off },
                                label = { Text(if (off == 0) "Đúng ngày" else "Trước $off ngày") },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = hour, onValueChange = { hour = it.filter(Char::isDigit).take(2) }, label = { Text("Giờ") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = minute, onValueChange = { minute = it.filter(Char::isDigit).take(2) }, label = { Text("Phút") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    if (offsets.isEmpty()) Text("Không chọn mốc nào = không nhắc.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionCard(title = "Liên kết thành viên (tùy chọn)") {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    FilterChip(selected = memberId == null, onClick = { memberId = null }, label = { Text("Không") })
                    members.forEach { m ->
                        FilterChip(selected = memberId == m.id, onClick = { memberId = m.id }, label = { Text(m.fullName) })
                    }
                }
            }

            SectionCard(title = "Ghi chú") {
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Ghi chú") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            }

            SectionCard(title = "Xem trước các lần sắp tới") {
                Column {
                    if (previewOccurrences.isEmpty()) Text("Không có lần nào trong 3 năm tới (kiểm tra ngày/tháng/năm).", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    previewOccurrences.forEach { occ ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${VietnameseText.weekday(occ.date)}, ${occ.date.dayOfMonth}/${occ.date.monthValue}/${occ.date.year}" + if (occ.isOverride) " (đã đổi)" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            if (!isNew && !occ.isOverride && recurrence != "NONE") {
                                TextButton(onClick = {
                                    viewModel.saveException(
                                        EventExceptionEntity(
                                            id = UUID.randomUUID().toString(),
                                            eventId = eventId!!,
                                            originalEpochDay = occ.date.toEpochDay(),
                                            action = "SKIP",
                                        ),
                                    )
                                    reloadTick++
                                }) { Text("Bỏ lần này") }
                            }
                        }
                    }
                }
            }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Hủy") }
                Button(
                    onClick = {
                        val d = day.toIntOrNull()
                        val m = month.toIntOrNull()
                        val y = year.toIntOrNull()
                        if (title.isBlank() || d == null || m == null || d !in 1..30 || m !in 1..12) {
                            error = "Vui lòng nhập tên và ngày hợp lệ (ngày 1–30, tháng 1–12)."
                            return@Button
                        }
                        if (calendarType == "LUNAR") {
                            if (y == null || y !in 1900..2100) { error = "Năm âm lịch phải từ 1900 đến 2100."; return@Button }
                            val check = engine.lunarToSolar(vn.lichgiadinhviet.calendar.LunarDate(d, m, y, isLeap))
                            if (check is vn.lichgiadinhviet.calendar.SolarDateResult.InvalidDate && recurrence != "YEARLY" && policy == RecurrenceCalculator.POLICY_SKIP) {
                                error = "Ngày âm không tồn tại: ${check.reason}. Chọn cách xử lý hoặc dùng chế độ lặp hàng năm."
                                return@Button
                            }
                        } else if (y != null) {
                            val ok = runCatching { LocalDate.of(y, m, d) }.isSuccess
                            if (!ok) { error = "Ngày dương lịch không hợp lệ."; return@Button }
                        }
                        val now = System.currentTimeMillis()
                        val existing = loaded.value?.event
                        val entity = buildEvent(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(), categoryId = categoryId, calendarType = calendarType,
                            day = d, month = m, year = y, isLeap = isLeap, recurrence = recurrence,
                            policy = policy, notes = notes.trim(), memberId = memberId,
                            created = existing?.createdAt ?: now,
                        )
                        val h = (hour.toIntOrNull() ?: settings.defaultReminderHour).coerceIn(0, 23)
                        val mi = (minute.toIntOrNull() ?: settings.defaultReminderMinute).coerceIn(0, 59)
                        val reminders = offsets.sorted().map {
                            ReminderEntity(id = "${entity.id}_$it", eventId = entity.id, offsetDays = it, hour = h, minute = mi)
                        }
                        viewModel.saveEvent(entity, reminders, onDone = onBack)
                    },
                    modifier = Modifier.weight(1f),
                    enabled = !invalidInput || recurrence == "YEARLY",
                ) { Text("Lưu sự kiện") }
            }
            if (invalidInput) {
                Text("Kiểm tra lại ngày, tháng, năm.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (showDelete && eventId != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Xóa sự kiện?") },
            text = { Text("Sự kiện và lịch nhắc của nó sẽ bị xóa. Thành viên gia đình liên kết không bị ảnh hưởng.") },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    viewModel.deleteEvent(eventId)
                    scope.launch { onBack() }
                }) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Hủy") } },
        )
    }
}

private fun buildEvent(
    id: String,
    title: String,
    categoryId: String?,
    calendarType: String,
    day: Int,
    month: Int,
    year: Int?,
    isLeap: Boolean,
    recurrence: String,
    policy: String,
    notes: String,
    memberId: String?,
    created: Long,
): EventEntity = EventEntity(
    id = id,
    title = title,
    categoryId = categoryId,
    calendarType = calendarType,
    day = day,
    month = month,
    year = year,
    isLeapMonth = isLeap,
    recurrence = recurrence,
    invalidDatePolicy = policy,
    notes = notes,
    memberId = memberId,
    createdAt = created,
    updatedAt = System.currentTimeMillis(),
)
