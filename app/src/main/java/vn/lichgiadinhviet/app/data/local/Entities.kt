package vn.lichgiadinhviet.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "events", indices = [Index("categoryId"), Index("memberId")])
data class EventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val categoryId: String?,
    /** "SOLAR" or "LUNAR" */
    val calendarType: String,
    val day: Int,
    val month: Int,
    val year: Int?,
    val isLeapMonth: Boolean = false,
    /** NONE, DAILY, WEEKLY, MONTHLY, YEARLY */
    val recurrence: String = "NONE",
    /** SKIP, USE_LAST_DAY, USE_FIRST_DAY — policy for an invalid recurring lunar date */
    val invalidDatePolicy: String = "SKIP",
    val notes: String = "",
    val memberId: String? = null,
    val imagePath: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)

@Serializable
@Entity(tableName = "event_categories")
data class EventCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String,
    val color: Long,
    val isDefault: Boolean = false,
)

@Serializable
@Entity(tableName = "family_members")
data class FamilyMemberEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val nickname: String = "",
    val avatarPath: String? = null,
    val gender: String? = null,
    val note: String = "",
    val birthCalendarType: String? = null,
    val birthDay: Int? = null,
    val birthMonth: Int? = null,
    val birthYear: Int? = null,
    val birthIsLeap: Boolean = false,
    val deathCalendarType: String? = null,
    val deathDay: Int? = null,
    val deathMonth: Int? = null,
    val deathYear: Int? = null,
    val deathIsLeap: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
) {
    val hasBirth: Boolean get() = birthDay != null && birthMonth != null
    val hasDeath: Boolean get() = deathDay != null && deathMonth != null
}

@Serializable
@Entity(
    tableName = "family_relationships",
    foreignKeys = [
        ForeignKey(entity = FamilyMemberEntity::class, parentColumns = ["id"], childColumns = ["memberAId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = FamilyMemberEntity::class, parentColumns = ["id"], childColumns = ["memberBId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("memberAId"), Index("memberBId")],
)
data class FamilyRelationshipEntity(
    @PrimaryKey val id: String,
    val memberAId: String,
    val memberBId: String,
    /** GRANDPARENT, PARENT, SPOUSE, CHILD, SIBLING, AUNT_UNCLE, OTHER */
    val relationshipType: String,
    val createdAt: Long,
)

@Serializable
@Entity(
    tableName = "event_members",
    primaryKeys = ["eventId", "memberId"],
    foreignKeys = [
        ForeignKey(entity = EventEntity::class, parentColumns = ["id"], childColumns = ["eventId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = FamilyMemberEntity::class, parentColumns = ["id"], childColumns = ["memberId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("memberId")],
)
data class EventMemberEntity(
    val eventId: String,
    val memberId: String,
)

@Serializable
@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(entity = EventEntity::class, parentColumns = ["id"], childColumns = ["eventId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("eventId")],
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    /** Days before the event day: 0, 1, 3, 7, ... */
    val offsetDays: Int,
    val hour: Int,
    val minute: Int,
)

@Serializable
@Entity(
    tableName = "event_exceptions",
    foreignKeys = [
        ForeignKey(entity = EventEntity::class, parentColumns = ["id"], childColumns = ["eventId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("eventId")],
)
data class EventExceptionEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    /** Epoch day of the occurrence that is changed. */
    val originalEpochDay: Long,
    /** SKIP (removed) or OVERRIDE (moved/renamed for this occurrence only). */
    val action: String,
    val overrideTitle: String? = null,
    val overrideEpochDay: Long? = null,
    val note: String = "",
)

@Serializable
@Entity(tableName = "widget_configs")
data class WidgetConfigEntity(
    @PrimaryKey val widgetId: String,
    val theme: String = "heritage",
    val layout: String = "2x2",
    val showLunar: Boolean = true,
    val showHoangDao: Boolean = true,
    val showEvents: Boolean = true,
    val background: String = "ivory",
)

@Serializable
@Entity(tableName = "personal_notes")
data class PersonalNoteEntity(
    @PrimaryKey val id: String,
    /** ISO date, yyyy-MM-dd */
    val date: String,
    val content: String,
    val updatedAt: Long,
)

@Serializable
@Entity(tableName = "app_content")
data class AppContentEntity(
    @PrimaryKey val id: String,
    val contentType: String,
    val content: String,
    val version: Int,
)
