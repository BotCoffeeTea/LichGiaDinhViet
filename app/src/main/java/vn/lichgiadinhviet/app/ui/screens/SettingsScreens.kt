package vn.lichgiadinhviet.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.launch
import vn.lichgiadinhviet.app.data.repository.BackupRepository
import vn.lichgiadinhviet.app.data.repository.ImportResult
import vn.lichgiadinhviet.app.data.repository.ThemeMode
import vn.lichgiadinhviet.app.ui.AppViewModel
import vn.lichgiadinhviet.app.ui.components.InfoRow
import vn.lichgiadinhviet.app.ui.components.SectionCard
import vn.lichgiadinhviet.app.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubScreen(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            content = { content() },
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenCulture: () -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateSafe()
    val context = LocalContext.current
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var scheduleMessage by remember { mutableStateOf<String?>(null) }

    SubScreen("Cài đặt", onBack) {
        SectionCard(title = "Giao diện") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    ThemeMode.entries.forEach { mode ->
                        val label = when (mode) {
                            ThemeMode.HERITAGE -> "Di sản Việt"
                            ThemeMode.MINIMAL -> "Tối giản"
                            ThemeMode.DARK -> "Tối"
                        }
                        if (settings.themeMode == mode) {
                            Button(onClick = { viewModel.setThemeMode(mode) }) { Text(label) }
                        } else {
                            OutlinedButton(onClick = { viewModel.setThemeMode(mode) }) { Text(label) }
                        }
                    }
                }
                Text("Chữ dùng font serif cho tiêu đề và ngày lớn; nội dung dùng sans-serif. Ứng dụng theo cỡ chữ hệ thống Android.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        SectionCard(title = "Hiển thị trên lịch") {
            Column {
                SwitchRow("Ngày âm lịch", settings.showLunar) { viewModel.setShowLunar(it) }
                SwitchRow("Can Chi", settings.showCanChi) { viewModel.setShowCanChi(it) }
                SwitchRow("Giờ hoàng đạo / hắc đạo", settings.showHoangDao) { viewModel.setShowHoangDao(it) }
                SwitchRow("Tiết khí", settings.showSolarTerms) { viewModel.setShowSolarTerms(it) }
                SwitchRow("Ngày lễ Việt Nam", settings.showHolidays) { viewModel.setShowHolidays(it) }
                SwitchRow("Sự kiện cá nhân", settings.showEvents) { viewModel.setShowEvents(it) }
            }
        }

        SectionCard(title = "Nhắc nhở") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                InfoRow("Giờ nhắc mặc định", "%02d:%02d".format(settings.defaultReminderHour, settings.defaultReminderMinute))
                val hour = settings.defaultReminderHour
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    listOf(6, 7, 8, 9, 20).forEach { h ->
                        TextButton(onClick = { viewModel.setReminderTime(h, 0) }) {
                            Text("%02d:00".format(h), fontWeight = if (hour == h) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    OutlinedButton(onClick = { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text("Cấp quyền thông báo")
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    OutlinedButton(onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                        }
                    }) { Text("Quyền báo thức chính xác") }
                }
                OutlinedButton(onClick = {
                    viewModel.rescheduleReminders { count ->
                        scheduleMessage = if (count > 0) "Đã lên lịch $count nhắc." else "Chưa có nhắc nào được lên lịch. Kiểm tra quyền thông báo và sự kiện có nhắc."
                    }
                }) { Text("Tính lại lịch nhắc") }
                scheduleMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
                Text(
                    "Nếu quyền báo thức chính xác bị tắt, Android có thể báo trễ. Trên Xiaomi/Redmi/POCO, bật “Tự khởi động” và đặt pin “Không hạn chế” cho ứng dụng để nhắc ổn định hơn. Ứng dụng không ép bạn tắt tối ưu pin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionCard(title = "Dữ liệu & văn hóa") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                OutlinedButton(onClick = onOpenBackup, modifier = Modifier.fillMaxWidth()) { Text("Sao lưu và khôi phục") }
                OutlinedButton(onClick = onOpenPrivacy, modifier = Modifier.fillMaxWidth()) { Text("Quyền riêng tư") }
                OutlinedButton(onClick = onOpenCulture, modifier = Modifier.fillMaxWidth()) { Text("Thư viện văn hóa Việt") }
            }
        }

        SectionCard(title = "Về ứng dụng") {
            Column {
                InfoRow("Tên", "Lịch Gia Đình Việt")
                InfoRow("Phiên bản", "1.0.0")
                InfoRow("Tagline", "Lịch Việt – Nếp nhà – Tình thân")
                InfoRow("Giá", "Miễn phí, không quảng cáo")
            }
        }
    }
}

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    SubScreen("Quyền riêng tư", onBack) {
        SectionCard(title = "Dữ liệu của bạn ở lại trên máy") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Ứng dụng không có tài khoản, không quảng cáo, không SDK theo dõi và không dùng Internet.", style = MaterialTheme.typography.bodyLarge)
                Text("Thông tin thành viên, ngày sinh, ngày mất, ngày giỗ, sự kiện, ghi chú và quan hệ gia đình được lưu trong cơ sở dữ liệu cục bộ trên thiết bị. Ứng dụng không gửi dữ liệu này đi đâu.", style = MaterialTheme.typography.bodyMedium)
                Text("Tệp sao lưu do bạn tự xuất ra và tự giữ. Ứng dụng không tự động tải tệp sao lưu lên máy chủ nào.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        SectionCard(title = "Quyền ứng dụng sử dụng") {
            Column {
                InfoRow("Thông báo", "Hiển thị nhắc sự kiện")
                InfoRow("Khởi động lại máy", "Phục hồi lịch nhắc sau khi khởi động")
                InfoRow("Báo thức chính xác", "Nhắc đúng giờ khi Android cho phép")
                InfoRow("Đặt hình nền", "Đặt hình nền lịch do bạn tạo")
            }
        }
        SectionCard(title = "Điều bạn nên biết") {
            Text("Dữ liệu gia đình rất riêng tư. Khi chia sẻ tệp sao lưu, hãy cẩn thận vì tệp chứa thông tin gia đình. Tệp sao lưu chưa được mã hóa bằng mật khẩu ở phiên bản 1.0.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun BackupScreen(onBack: () -> Unit) {
    SubScreen("Sao lưu và khôi phục", onBack) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val repository = remember { BackupRepository(context) }
        var message by remember { mutableStateOf<String?>(null) }
        var pendingExportUri by remember { mutableStateOf<Uri?>(null) }
        val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            val target = uri ?: return@rememberLauncherForActivityResult
            scope.launch {
                val stream = runCatching { context.contentResolver.openOutputStream(target) }.getOrNull()
                if (stream == null) { message = "Không mở được tệp để ghi."; return@launch }
                val result = repository.exportTo(stream)
                message = result.fold(
                    onSuccess = { "Đã xuất sao lưu: ${it.events.size} sự kiện, ${it.members.size} thành viên." },
                    onFailure = { "Xuất sao lưu thất bại: ${it.message}" },
                )
            }
        }
        val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val source = uri ?: return@rememberLauncherForActivityResult
            scope.launch {
                val stream = runCatching { context.contentResolver.openInputStream(source) }.getOrNull()
                if (stream == null) { message = "Không đọc được tệp."; return@launch }
                when (val r = repository.importFrom(stream)) {
                    is ImportResult.Success -> message = "Khôi phục xong: ${r.events} sự kiện, ${r.members} thành viên." +
                        (r.safetyBackupPath?.let { "\nBản sao an toàn trước khi khôi phục: $it" } ?: "")
                    is ImportResult.Invalid -> message = "Không khôi phục: ${r.reason}\nDữ liệu hiện tại không bị thay đổi."
                }
            }
        }
        SectionCard(title = "Xuất sao lưu") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Tạo tệp ${repository.suggestedFileName()} chứa sự kiện, thành viên, quan hệ, nhắc nhở và ghi chú.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { exportLauncher.launch(repository.suggestedFileName()) }) { Text("Xuất tệp sao lưu") }
            }
        }
        SectionCard(title = "Khôi phục từ sao lưu") {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text("Ứng dụng kiểm tra tệp trước. Tệp lỗi sẽ không ghi đè dữ liệu hiện tại. Trước khi khôi phục, ứng dụng tự tạo một bản sao an toàn trong bộ nhớ ứng dụng.", style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*")) }) { Text("Chọn tệp để khôi phục") }
            }
        }
        message?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
    }
}
