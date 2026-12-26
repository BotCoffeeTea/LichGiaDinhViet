package vn.lichgiadinhviet.app.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        EventEntity::class,
        EventCategoryEntity::class,
        FamilyMemberEntity::class,
        FamilyRelationshipEntity::class,
        EventMemberEntity::class,
        ReminderEntity::class,
        EventExceptionEntity::class,
        WidgetConfigEntity::class,
        PersonalNoteEntity::class,
        AppContentEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun familyDao(): FamilyDao
    abstract fun miscDao(): MiscDao

    companion object {
        const val NAME = "lichgiadinhviet.db"

        @Volatile private var instance: AppDatabase? = null

        /** Used by widgets and other non-Hilt entry points. */
        fun getInstance(context: android.content.Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NAME)
                    .addMigrations(*MIGRATIONS)
                    .build()
                    .also { instance = it }
            }

        /** Registry of migrations. Never add destructive migrations. */
        val MIGRATIONS: Array<Migration> = emptyArray()

        /** Seed default categories with deterministic IDs. */
        val DEFAULT_CATEGORIES = listOf(
            EventCategoryEntity("cat_gio", "Ngày giỗ", "🕯️", 0xFF806044, true),
            EventCategoryEntity("cat_sinhnhat", "Sinh nhật", "🎂", 0xFFD6B66D, true),
            EventCategoryEntity("cat_cuoi", "Lễ cưới", "💍", 0xFFA83C32, true),
            EventCategoryEntity("cat_embe", "Em bé", "🍼", 0xFF53634B, true),
            EventCategoryEntity("cat_kyniem", "Kỷ niệm gia đình", "🏡", 0xFF806044, true),
            EventCategoryEntity("cat_le", "Ngày lễ Việt Nam", "🇻🇳", 0xFFA83C32, true),
            EventCategoryEntity("cat_nhac", "Nhắc việc cá nhân", "📌", 0xFF53634B, true),
            EventCategoryEntity("cat_khac", "Khác", "📅", 0xFF382B20, true),
        )
    }
}

@Suppress("unused")
private val SAMPLE_MIGRATION_TEMPLATE = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Template only; add real migrations here when the schema changes.
    }
}
