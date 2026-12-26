package vn.lichgiadinhviet.app.ui.screens

import android.app.WallpaperManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.lichgiadinhviet.app.ui.AppViewModel
import vn.lichgiadinhviet.app.ui.components.SectionCard
import vn.lichgiadinhviet.app.ui.presentation.CalendarPresenter
import vn.lichgiadinhviet.app.ui.theme.Spacing
import vn.lichgiadinhviet.app.ui.wallpaper.WallpaperConfig
import vn.lichgiadinhviet.app.ui.wallpaper.WallpaperRenderer
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
    onOpenCulture: () -> Unit,
    viewModel: AppViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateSafe()
    val events by viewModel.events.collectAsStateSafe()
    val engine = viewModel.engine
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val today = remember { LocalDate.now() }

    var template by rememberSaveable { mutableStateOf("heritage") }
    var illustration by rememberSaveable { mutableStateOf("sen") }
    var bgColor by rememberSaveable { mutableStateOf(0xFFE9D7B5L) }
    var showLunar by rememberSaveable { mutableStateOf(true) }
    var showSolar by rememberSaveable { mutableStateOf(true) }
    var showEvents by rememberSaveable { mutableStateOf(true) }
    var message by remember { mutableStateOf<String?>(null) }

    val accent = when (template) {
        "minimal" -> 0xFF806044L
        "moss" -> 0xFFA83C32L
        else -> 0xFFA83C32L
    }
    val textColor = if (template == "minimal") 0xFF382B20L else 0xFF382B20L
    val todayEvents = remember(events, today) {
        CalendarPresenter.occurrencesByDate(events, today, today, engine, today)[today]?.map { it.second.title } ?: emptyList()
    }
    val config = WallpaperConfig(
        template = template,
        background = bgColor,
        accent = accent,
        textColor = textColor,
        illustration = illustration,
        showSolar = showSolar,
        showLunar = showLunar,
        showEvents = showEvents,
        events = todayEvents,
    )
    val bitmap = remember(config, today) { WallpaperRenderer.render(context, config, today, engine) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Giao diện", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            SectionCard(title = "Tờ lịch của tôi") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Xem trước hình nền lịch",
                        modifier = Modifier.fillMaxWidth().height(420.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Text("Mẫu", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        listOf("heritage" to "Di sản", "minimal" to "Tối giản", "moss" to "Xanh rêu").forEach { (k, label) ->
                            FilterChip(selected = template == k, onClick = {
                                template = k
                                bgColor = when (k) {
                                    "minimal" -> 0xFFF8F1E1L
                                    "moss" -> 0xFFDCE6D5L
                                    else -> 0xFFE9D7B5L
                                }
                            }, label = { Text(label) })
                        }
                    }
                    Text("Màu nền", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        listOf(0xFFE9D7B5L to "Giấy ngà", 0xFFF6EEDD to "Trắng ngà", 0xFFDCE6D5L to "Xanh nhạt", 0xFFF3D9D2L to "Đỏ nhạt").forEach { (c, label) ->
                            FilterChip(selected = bgColor == c, onClick = { bgColor = c }, label = { Text(label) })
                        }
                    }
                    Text("Hình minh họa", style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        listOf("sen" to "Hoa sen", "tre" to "Tre", "nui" to "Đồi núi", "none" to "Không").forEach { (k, label) ->
                            FilterChip(selected = illustration == k, onClick = { illustration = k }, label = { Text(label) })
                        }
                    }
                    listOf(
                        Triple("Hiện ngày dương", showSolar) { v: Boolean -> showSolar = v },
                        Triple("Hiện ngày âm", showLunar) { v: Boolean -> showLunar = v },
                        Triple("Hiện sự kiện hôm nay", showEvents) { v: Boolean -> showEvents = v },
                    ).forEach { (label, checked, onChange) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, modifier = Modifier.weight(1f))
                            Switch(checked = checked, onCheckedChange = onChange)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        Button(onClick = {
                            scope.launch {
                                val saved = withContext(Dispatchers.IO) {
                                    WallpaperRenderer.saveToGallery(context, bitmap, "ToLich_${today}.png")
                                }
                                message = saved ?: "Không lưu được ảnh. Hãy kiểm tra dung lượng máy."
                            }
                        }, modifier = Modifier.weight(1f)) { Text("Lưu ảnh") }
                        OutlinedButton(onClick = {
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) {
                                    runCatching {
                                        WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                                    }.isSuccess
                                }
                                message = if (ok) "Đã đặt làm hình nền." else "Không đặt được hình nền trên thiết bị này."
                            }
                        }, modifier = Modifier.weight(1f)) { Text("Đặt hình nền") }
                    }
                    message?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
                    Text("Hình minh họa được vẽ bằng mã nguồn của ứng dụng, không dùng ảnh Internet hay tranh chưa rõ giấy phép. Ứng dụng không tự đổi hình nền theo ngày.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionCard(title = "Widget màn hình chính") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text("Ba preset: 2×2 (ngày dương, âm, thứ), 2×4 (ngày tháng, giờ hoàng đạo, sự kiện), 4×4 (lịch tháng, ngày âm, ngày lễ, sự kiện).", style = MaterialTheme.typography.bodyMedium)
                    Text("Thêm widget: nhấn giữ vùng trống trên màn hình chính → Tiện ích → Lịch Gia Đình Việt. Kích thước là preset theo lưới, widget co giãn theo kích thước thực tế.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Chủ đề widget", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        listOf("heritage" to "Di sản", "minimal" to "Tối giản").forEach { (k, label) ->
                            FilterChip(selected = settings.widgetTheme == k, onClick = { viewModel.setWidgetTheme(k) }, label = { Text(label) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Hiện ngày âm", modifier = Modifier.weight(1f))
                        Switch(checked = settings.widgetShowLunar, onCheckedChange = { viewModel.setWidgetShowLunar(it) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Hiện giờ hoàng đạo", modifier = Modifier.weight(1f))
                        Switch(checked = settings.widgetShowHoangDao, onCheckedChange = { viewModel.setWidgetShowHoangDao(it) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Hiện sự kiện", modifier = Modifier.weight(1f))
                        Switch(checked = settings.widgetShowEvents, onCheckedChange = { viewModel.setWidgetShowEvents(it) })
                    }
                    Text("Widget cập nhật theo ngày và khi bạn mở ứng dụng. Một số launcher có thể làm mới chậm hơn.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionCard(title = "Văn hóa Việt") {
                Column {
                    Text("24 tiết khí, ngày lễ, phong tục và câu tục ngữ Việt Nam.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = onOpenCulture, modifier = Modifier.padding(top = Spacing.sm)) { Text("Mở thư viện văn hóa") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CultureScreen(onBack: () -> Unit) {
    var section by rememberSaveable { mutableStateOf("tet") }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Văn hóa Việt", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.lg).padding(bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                CultureContent.sections.forEach { s ->
                    FilterChip(selected = section == s.id, onClick = { section = s.id }, label = { Text(s.title) })
                }
            }
            val current = CultureContent.sections.first { it.id == section }
            SectionCard(title = current.title) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    current.paragraphs.forEach { p ->
                        Text(p.first, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(p.second, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Text("Nội dung văn hóa mang tính tham khảo, không thay thế tài liệu lịch sử chính thức. Phong tục dân gian không phải là cơ sở khoa học.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
