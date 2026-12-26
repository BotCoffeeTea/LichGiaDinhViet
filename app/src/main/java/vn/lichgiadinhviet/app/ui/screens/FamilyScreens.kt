package vn.lichgiadinhviet.app.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import vn.lichgiadinhviet.app.data.local.FamilyMemberEntity
import vn.lichgiadinhviet.app.domain.MemorialCalculator
import vn.lichgiadinhviet.app.ui.AppViewModel
import vn.lichgiadinhviet.app.ui.VietnameseText
import vn.lichgiadinhviet.app.ui.components.EmptyState
import vn.lichgiadinhviet.app.ui.components.InfoRow
import vn.lichgiadinhviet.app.ui.components.SectionCard
import vn.lichgiadinhviet.app.ui.components.Tag
import vn.lichgiadinhviet.app.ui.presentation.CalendarPresenter
import vn.lichgiadinhviet.app.ui.theme.Spacing
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyScreen(
    onOpenMember: (String) -> Unit,
    onAddMember: () -> Unit,
    onOpenMemorial: () -> Unit,
    onOpenTree: () -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val members by viewModel.members.collectAsStateSafe()
    val today = remember { LocalDate.now() }
    val upcoming = remember(members) { CalendarPresenter.upcomingFamilyDays(members, viewModel.engine, today).take(4) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sổ Nếp Nhà", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddMember,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Thêm thành viên") },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedButton(onClick = onOpenMemorial, modifier = Modifier.weight(1f)) { Text("🕯️ Sổ giỗ") }
                OutlinedButton(onClick = onOpenTree, modifier = Modifier.weight(1f)) { Text("🌳 Gia phả") }
            }
            if (upcoming.isNotEmpty()) {
                SectionCard(title = "Ngày sắp tới") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        upcoming.forEach { (label, next) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Tag("${next.solarDate.dayOfMonth}/${next.solarDate.monthValue} • còn ${next.daysLeft} ngày")
                            }
                        }
                    }
                }
            }
            Text("Thành viên (${members.size})", style = MaterialTheme.typography.titleMedium)
            if (members.isEmpty()) {
                EmptyState("Chưa có thành viên. Thêm ông bà, cha mẹ, con cháu để lưu ngày sinh và ngày giỗ.")
            }
            members.forEach { m ->
                Card(
                    onClick = { onOpenMember(m.id) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (m.hasDeath) "🕯️" else "👤", style = MaterialTheme.typography.titleLarge)
                        Column(Modifier.weight(1f).padding(start = Spacing.md)) {
                            Text(m.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                listOfNotNull(
                                    m.nickname.takeIf { it.isNotBlank() }?.let { "($it)" },
                                    if (m.hasBirth) "Sinh: ${m.birthDay}/${m.birthMonth}${if (m.birthCalendarType == "LUNAR") " âm" else ""}" else null,
                                    if (m.hasDeath) "Mất: ${m.deathDay}/${m.deathMonth}${if (m.deathCalendarType == "LUNAR") " âm" else ""}" else null,
                                ).joinToString(" • ").ifBlank { "Chưa có ngày sinh/ngày mất" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberEditScreen(
    memberId: String?,
    onBack: () -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val isNew = memberId == null || memberId == "new"
    var fullName by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var birthType by rememberSaveable { mutableStateOf("LUNAR") }
    var birthDay by rememberSaveable { mutableStateOf("") }
    var birthMonth by rememberSaveable { mutableStateOf("") }
    var birthYear by rememberSaveable { mutableStateOf("") }
    var birthLeap by rememberSaveable { mutableStateOf(false) }
    var deathType by rememberSaveable { mutableStateOf("LUNAR") }
    var deathDay by rememberSaveable { mutableStateOf("") }
    var deathMonth by rememberSaveable { mutableStateOf("") }
    var deathYear by rememberSaveable { mutableStateOf("") }
    var deathLeap by rememberSaveable { mutableStateOf(false) }
    var createdAt by remember { mutableStateOf(0L) }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(memberId) {
        if (!isNew && !loaded) {
            viewModel.getMember(memberId!!)?.let { m ->
                fullName = m.fullName
                nickname = m.nickname
                gender = m.gender ?: ""
                note = m.note
                m.birthCalendarType?.let { birthType = it }
                birthDay = m.birthDay?.toString() ?: ""
                birthMonth = m.birthMonth?.toString() ?: ""
                birthYear = m.birthYear?.toString() ?: ""
                birthLeap = m.birthIsLeap
                m.deathCalendarType?.let { deathType = it }
                deathDay = m.deathDay?.toString() ?: ""
                deathMonth = m.deathMonth?.toString() ?: ""
                deathYear = m.deathYear?.toString() ?: ""
                deathLeap = m.deathIsLeap
                createdAt = m.createdAt
                loaded = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isNew) "Thêm thành viên" else "Sửa thành viên", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") } },
                actions = {
                    if (!isNew) IconButton(onClick = { showDelete = true }) { Icon(Icons.Default.Delete, contentDescription = "Xóa") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            SectionCard(title = "Hồ sơ") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Họ và tên *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text("Tên gọi ở nhà") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        listOf("" to "Không rõ", "MALE" to "Nam", "FEMALE" to "Nữ").forEach { (v, label) ->
                            FilterChip(selected = gender == v, onClick = { gender = v }, label = { Text(label) })
                        }
                    }
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Ghi chú") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                }
            }
            DateSection(
                title = "Ngày sinh",
                type = birthType, onType = { birthType = it },
                day = birthDay, onDay = { birthDay = it.filter(Char::isDigit).take(2) },
                month = birthMonth, onMonth = { birthMonth = it.filter(Char::isDigit).take(2) },
                year = birthYear, onYear = { birthYear = it.filter(Char::isDigit).take(4) },
                leap = birthLeap, onLeap = { birthLeap = !birthLeap },
                yearRequired = false,
            )
            DateSection(
                title = "Ngày mất / ngày giỗ",
                type = deathType, onType = { deathType = it },
                day = deathDay, onDay = { deathDay = it.filter(Char::isDigit).take(2) },
                month = deathMonth, onMonth = { deathMonth = it.filter(Char::isDigit).take(2) },
                year = deathYear, onYear = { deathYear = it.filter(Char::isDigit).take(4) },
                leap = deathLeap, onLeap = { deathLeap = !deathLeap },
                yearRequired = false,
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Hủy") }
                Button(
                    onClick = {
                        if (fullName.isBlank()) { error = "Vui lòng nhập họ và tên."; return@Button }
                        fun valid(type: String?, d: String, m: String): String? {
                            if (d.isBlank() && m.isBlank()) return null
                            val dd = d.toIntOrNull(); val mm = m.toIntOrNull()
                            if (dd == null || mm == null || dd !in 1..31 || mm !in 1..12) return "Ngày/tháng không hợp lệ."
                            if (type == "LUNAR" && dd > 30) return "Ngày âm tối đa là 30."
                            return null
                        }
                        valid(birthType, birthDay, birthMonth)?.let { error = "Ngày sinh: $it"; return@Button }
                        valid(deathType, deathDay, deathMonth)?.let { error = "Ngày mất: $it"; return@Button }
                        val now = System.currentTimeMillis()
                        val member = FamilyMemberEntity(
                            id = memberId?.takeIf { !isNew } ?: UUID.randomUUID().toString(),
                            fullName = fullName.trim(),
                            nickname = nickname.trim(),
                            gender = gender.ifBlank { null },
                            note = note.trim(),
                            birthCalendarType = birthDay.ifBlank { null }?.let { birthType },
                            birthDay = birthDay.toIntOrNull(),
                            birthMonth = birthMonth.toIntOrNull(),
                            birthYear = birthYear.toIntOrNull(),
                            birthIsLeap = birthLeap,
                            deathCalendarType = deathDay.ifBlank { null }?.let { deathType },
                            deathDay = deathDay.toIntOrNull(),
                            deathMonth = deathMonth.toIntOrNull(),
                            deathYear = deathYear.toIntOrNull(),
                            deathIsLeap = deathLeap,
                            createdAt = createdAt.takeIf { it != 0L } ?: now,
                            updatedAt = now,
                        )
                        viewModel.saveMember(member, onDone = onBack)
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Lưu") }
            }
        }
    }

    if (showDelete && memberId != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Xóa thành viên?") },
            text = { Text("Chọn cách xử lý các sự kiện đang gắn với thành viên này. Sự kiện sẽ không bị xóa âm thầm.") },
            confirmButton = {
                TextButton(onClick = { showDelete = false; viewModel.deleteMember(memberId, deleteLinkedEvents = false, onDone = onBack) }) {
                    Text("Giữ sự kiện, chỉ bỏ liên kết")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showDelete = false; viewModel.deleteMember(memberId, deleteLinkedEvents = true, onDone = onBack) }) {
                        Text("Xóa cả sự kiện", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = { showDelete = false }) { Text("Hủy") }
                }
            },
        )
    }
}

@Composable
private fun DateSection(
    title: String,
    type: String,
    onType: (String) -> Unit,
    day: String,
    onDay: (String) -> Unit,
    month: String,
    onMonth: (String) -> Unit,
    year: String,
    onYear: (String) -> Unit,
    leap: Boolean,
    onLeap: () -> Unit,
    yearRequired: Boolean,
) {
    SectionCard(title = title) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                FilterChip(selected = type == "LUNAR", onClick = { onType("LUNAR") }, label = { Text("Âm lịch") })
                FilterChip(selected = type == "SOLAR", onClick = { onType("SOLAR") }, label = { Text("Dương lịch") })
                if (type == "LUNAR") {
                    FilterChip(selected = leap, onClick = onLeap, label = { Text("Nhuận") })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                OutlinedTextField(value = day, onValueChange = onDay, label = { Text("Ngày") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = month, onValueChange = onMonth, label = { Text("Tháng") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = year, onValueChange = onYear, label = { Text(if (yearRequired) "Năm *" else "Năm") }, modifier = Modifier.weight(1.3f), singleLine = true)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberDetailScreen(memberId: String, onBack: () -> Unit, onEdit: (String) -> Unit, viewModel: AppViewModel = hiltViewModel()) {
    val engine = viewModel.engine
    val members by viewModel.members.collectAsStateSafe()
    val relationships by viewModel.relationships.collectAsStateSafe()
    val events by viewModel.events.collectAsStateSafe()
    val today = remember { LocalDate.now() }
    val member = remember(members, memberId) { members.firstOrNull { it.id == memberId } }
    val linkedEvents = remember(events, memberId) { events.filter { it.event.memberId == memberId } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(member?.fullName ?: "Thành viên", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") } },
                actions = { IconButton(onClick = { onEdit(memberId) }) { Text("Sửa") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        if (member == null) {
            EmptyState("Không tìm thấy thành viên.")
        } else {
            Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                SectionCard(title = "Hồ sơ") {
                    Column {
                        if (member.nickname.isNotBlank()) InfoRow("Tên gọi", member.nickname)
                        InfoRow("Giới tính", when (member.gender) { "MALE" -> "Nam"; "FEMALE" -> "Nữ"; else -> "Không rõ" })
                        if (member.hasBirth) InfoRow("Ngày sinh", MemorialCalculator.displayDate(member.birthCalendarType, member.birthDay, member.birthMonth, member.birthYear, member.birthIsLeap, engine))
                        if (member.hasDeath) InfoRow("Ngày mất", MemorialCalculator.displayDate(member.deathCalendarType, member.deathDay, member.deathMonth, member.deathYear, member.deathIsLeap, engine))
                        if (member.note.isNotBlank()) InfoRow("Ghi chú", member.note)
                    }
                }
                if (member.hasDeath) {
                    val next = remember(member, today) { MemorialCalculator.memberMemorialNext(member, engine, today) }
                    SectionCard(title = "Ngày giỗ sắp tới") {
                        if (next == null) Text("Không tính được ngày giỗ.", style = MaterialTheme.typography.bodyMedium)
                        else Column {
                            InfoRow("Ngày giỗ", "${VietnameseText.weekday(next.solarDate)}, ${next.solarDate.dayOfMonth}/${next.solarDate.monthValue}/${next.solarDate.year}")
                            next.lunarDate?.let { InfoRow("Âm lịch", "${it.day}/${it.month}/${it.year}${if (it.isLeapMonth) " nhuận" else ""}") }
                            InfoRow("Còn lại", "${next.daysLeft} ngày")
                        }
                    }
                }
                if (member.hasBirth) {
                    val nextBirthday = remember(member, today) { MemorialCalculator.memberBirthdayThisYear(member, engine, today) }
                    nextBirthday?.let { nb ->
                        SectionCard(title = "Sinh nhật sắp tới") {
                            Column {
                                InfoRow("Ngày", "${VietnameseText.weekday(nb.solarDate)}, ${nb.solarDate.dayOfMonth}/${nb.solarDate.monthValue}/${nb.solarDate.year}")
                                InfoRow("Còn lại", "${nb.daysLeft} ngày")
                            }
                        }
                    }
                }
                SectionCard(title = "Quan hệ gia đình") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val rels = relationships.filter { it.memberAId == memberId || it.memberBId == memberId }
                        if (rels.isEmpty()) Text("Chưa có quan hệ nào.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        rels.forEach { rel ->
                            val otherId = if (rel.memberAId == memberId) rel.memberBId else rel.memberAId
                            val other = members.firstOrNull { it.id == otherId }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${VietnameseText.relationshipLabel(rel.relationshipType)}: ${other?.fullName ?: "?"}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                TextButton(onClick = { viewModel.deleteRelationship(rel.id) }) { Text("Bỏ") }
                            }
                        }
                        if (members.size > 1) {
                            var showAdd by rememberSaveable { mutableStateOf(false) }
                            OutlinedButton(onClick = { showAdd = !showAdd }) { Text(if (showAdd) "Đóng" else "Thêm quan hệ") }
                            if (showAdd) {
                                var otherId by rememberSaveable { mutableStateOf<String?>(null) }
                                var type by rememberSaveable { mutableStateOf("PARENT") }
                                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                    Text("Người liên quan", style = MaterialTheme.typography.labelLarge)
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                        members.filter { it.id != memberId }.forEach { m ->
                                            FilterChip(selected = otherId == m.id, onClick = { otherId = m.id }, label = { Text(m.fullName) })
                                        }
                                    }
                                    Text("Quan hệ của ${member.fullName} với người đó", style = MaterialTheme.typography.labelLarge)
                                    val types = listOf("GRANDPARENT", "PARENT", "SPOUSE", "CHILD", "SIBLING", "AUNT_UNCLE", "OTHER")
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                        types.forEach { t ->
                                            FilterChip(selected = type == t, onClick = { type = t }, label = { Text(VietnameseText.relationshipLabel(t)) })
                                        }
                                    }
                                    Button(enabled = otherId != null, onClick = {
                                        viewModel.saveRelationship(memberId, otherId!!, type)
                                        showAdd = false
                                    }) { Text("Lưu quan hệ") }
                                }
                            }
                        }
                    }
                }
                SectionCard(title = "Sự kiện đã gắn (${linkedEvents.size})") {
                    Column {
                        if (linkedEvents.isEmpty()) Text("Chưa có sự kiện nào gắn với thành viên này.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        linkedEvents.forEach { item ->
                            Text("• ${item.event.title} (${VietnameseText.eventDateLabel(item.event)})", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemorialBookScreen(onBack: () -> Unit, onOpenMember: (String) -> Unit, viewModel: AppViewModel = hiltViewModel()) {
    val members by viewModel.members.collectAsStateSafe()
    val engine = viewModel.engine
    val today = remember { LocalDate.now() }
    val deceased = members.filter { it.hasDeath }.map { m -> m to MemorialCalculator.memberMemorialNext(m, engine, today) }
        .sortedBy { it.second?.solarDate }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sổ giỗ gia đình", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (deceased.isEmpty()) {
                EmptyState("Chưa có ngày giỗ. Thêm ngày mất cho thành viên trong Sổ Nếp Nhà.")
            }
            deceased.forEach { (m, next) ->
                Card(
                    onClick = { onOpenMember(m.id) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                ) {
                    Column(Modifier.padding(Spacing.lg)) {
                        Text(m.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        val lunarDate = m.deathCalendarType == "LUNAR"
                        Text(
                            "Ngày giỗ: ${m.deathDay}/${m.deathMonth}" + (if (m.deathIsLeap) " nhuận" else "") + if (lunarDate) " âm lịch" else " dương lịch",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (next != null) {
                            Spacer(Modifier.height(4.dp))
                            Text("Kế tiếp: ${next.solarDate.dayOfMonth}/${next.solarDate.monthValue}/${next.solarDate.year} (còn ${next.daysLeft} ngày)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            next.lunarDate?.let {
                                Text("Âm lịch: ${it.day}/${it.month}/${it.year}${if (it.isLeapMonth) " nhuận" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            Text("Chưa tính được ngày giỗ sắp tới.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                        }
                        val reminderStatus = if (m.deathDay == 29 || m.deathMonth == null) "Nên tạo sự kiện lặp hàng năm để nhận nhắc" else "Tạo sự kiện “Ngày giỗ” để nhận nhắc"
                        Text("Nhắc nhở: $reminderStatus", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyTreeScreen(onBack: () -> Unit, onOpenMember: (String) -> Unit, viewModel: AppViewModel = hiltViewModel()) {
    val members by viewModel.members.collectAsStateSafe()
    val relationships by viewModel.relationships.collectAsStateSafe()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gia phả", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (members.isEmpty()) EmptyState("Chưa có thành viên để dựng gia phả.")
            val types = listOf("GRANDPARENT", "PARENT", "SPOUSE", "CHILD", "SIBLING", "AUNT_UNCLE", "OTHER")
            types.forEach { type ->
                val rels = relationships.filter { it.relationshipType == type }
                if (rels.isNotEmpty()) {
                    SectionCard(title = VietnameseText.relationshipLabel(type)) {
                        Column {
                            rels.forEach { rel ->
                                val a = members.firstOrNull { it.id == rel.memberAId }?.fullName ?: "?"
                                val b = members.firstOrNull { it.id == rel.memberBId }?.fullName ?: "?"
                                Text("$a  ↔  $b", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }
                    }
                }
            }
            SectionCard(title = "Thành viên") {
                Column {
                    members.forEach { m ->
                        Text(
                            m.fullName,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth().clickable { onOpenMember(m.id) }.padding(vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}
