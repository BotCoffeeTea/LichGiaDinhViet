package vn.lichgiadinhviet.app.data.repository

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import vn.lichgiadinhviet.app.data.local.AppDatabase
import vn.lichgiadinhviet.app.data.local.EventCategoryEntity
import vn.lichgiadinhviet.app.data.local.EventEntity
import vn.lichgiadinhviet.app.data.local.EventExceptionEntity
import vn.lichgiadinhviet.app.data.local.FamilyMemberEntity
import vn.lichgiadinhviet.app.data.local.FamilyRelationshipEntity
import vn.lichgiadinhviet.app.data.local.PersonalNoteEntity
import vn.lichgiadinhviet.app.data.local.ReminderEntity
import vn.lichgiadinhviet.app.data.local.WidgetConfigEntity
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupPackage(
    val format: String = FORMAT,
    val schemaVersion: Int = SCHEMA_VERSION,
    val exportedAt: Long = 0,
    val appVersion: String = "",
    val events: List<EventEntity> = emptyList(),
    val categories: List<EventCategoryEntity> = emptyList(),
    val members: List<FamilyMemberEntity> = emptyList(),
    val relationships: List<FamilyRelationshipEntity> = emptyList(),
    val reminders: List<ReminderEntity> = emptyList(),
    val exceptions: List<EventExceptionEntity> = emptyList(),
    val notes: List<PersonalNoteEntity> = emptyList(),
    val widgetConfigs: List<WidgetConfigEntity> = emptyList(),
) {
    companion object {
        const val FORMAT = "LGV_BACKUP"
        const val SCHEMA_VERSION = 1
    }
}

sealed interface ImportResult {
    data class Success(val events: Int, val members: Int, val safetyBackupPath: String?) : ImportResult
    data class Invalid(val reason: String) : ImportResult
}

@Singleton
class BackupRepository @Inject constructor(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val db: AppDatabase get() = AppDatabase.getInstance(context)

    suspend fun exportTo(output: OutputStream): Result<BackupPackage> = withContext(Dispatchers.IO) {
        runCatching {
            val pkg = collectPackage()
            output.use { it.write(json.encodeToString(pkg).toByteArray(Charsets.UTF_8)) }
            pkg
        }
    }

    private suspend fun collectPackage(): BackupPackage {
        val eventDao = db.eventDao()
        val familyDao = db.familyDao()
        val miscDao = db.miscDao()
        val all = eventDao.getAllOnce()
        return BackupPackage(
            exportedAt = System.currentTimeMillis(),
            appVersion = "1.0.0",
            events = all.map { it.event },
            categories = eventDao.getCategoriesOnce(),
            members = familyDao.getMembersOnce(),
            relationships = familyDao.getRelationshipsOnce(),
            reminders = all.flatMap { it.reminders },
            exceptions = all.flatMap { it.exceptions },
            notes = miscDao.getNotesOnce(),
        )
    }

    /** Validates [input] first, writes a safety backup of current data, then restores. Nothing is overwritten on invalid input. */
    suspend fun importFrom(input: InputStream): ImportResult = withContext(Dispatchers.IO) {
        val text = runCatching { input.use { it.readBytes().toString(Charsets.UTF_8) } }.getOrNull()
            ?: return@withContext ImportResult.Invalid("Không đọc được tệp.")
        val pkg = runCatching { json.decodeFromString<BackupPackage>(text) }.getOrNull()
            ?: return@withContext ImportResult.Invalid("Tệp không đúng định dạng sao lưu.")
        if (pkg.format != BackupPackage.FORMAT) return@withContext ImportResult.Invalid("Không phải tệp sao lưu Lịch Gia Đình Việt.")
        if (pkg.schemaVersion > BackupPackage.SCHEMA_VERSION) return@withContext ImportResult.Invalid("Tệp được tạo bởi phiên bản mới hơn. Hãy cập nhật ứng dụng.")
        // Referential integrity checks
        val categoryIds = pkg.categories.map { it.id }.toSet()
        val memberIds = pkg.members.map { it.id }.toSet()
        val eventIds = pkg.events.map { it.id }.toSet()
        if (pkg.events.any { it.day !in 1..31 || it.month !in 1..12 }) return@withContext ImportResult.Invalid("Dữ liệu sự kiện không hợp lệ.")
        if (pkg.reminders.any { it.eventId !in eventIds }) return@withContext ImportResult.Invalid("Dữ liệu nhắc không khớp sự kiện.")
        if (pkg.relationships.any { it.memberAId !in memberIds || it.memberBId !in memberIds }) return@withContext ImportResult.Invalid("Dữ liệu quan hệ không khớp thành viên.")
        if (pkg.events.any { it.categoryId != null && it.categoryId !in categoryIds }) return@withContext ImportResult.Invalid("Dữ liệu nhóm sự kiện không hợp lệ.")

        // Safety backup before replacing data
        val safetyFile = java.io.File(context.filesDir, "TruocKhiKhoiPhuc_${stamp()}.lgvbackup")
        val safetyPath = runCatching {
            safetyFile.outputStream().use { json.encodeToString(collectPackage()).let { s -> it.write(s.toByteArray()) } }
            safetyFile.absolutePath
        }.getOrNull()

        runCatching {
            db.withTransaction {
                val eventDao = db.eventDao()
                eventDao.clearEventMembers()
                eventDao.clearEvents()
                eventDao.clearCategories()
                db.familyDao().clearRelationships()
                db.familyDao().clearMembers()
                pkg.categories.forEach { eventDao.upsertCategory(it) }
                pkg.members.forEach { db.familyDao().upsertMember(it) }
                pkg.events.forEach { eventDao.upsert(it) }
                pkg.relationships.forEach { db.familyDao().upsertRelationship(it) }
                pkg.reminders.forEach { eventDao.upsertReminder(it) }
                pkg.exceptions.forEach { eventDao.upsertException(it) }
                pkg.notes.forEach { db.miscDao().upsertNote(it) }
            }
        }.onFailure { return@withContext ImportResult.Invalid("Khôi phục thất bại: ${it.message ?: "lỗi không xác định"}") }
        ImportResult.Success(pkg.events.size, pkg.members.size, safetyPath)
    }

    fun suggestedFileName(): String = "LichGiaDinhViet_Backup_${stamp()}.lgvbackup"

    private fun stamp(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
}
