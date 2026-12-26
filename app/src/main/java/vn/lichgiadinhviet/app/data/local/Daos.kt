package vn.lichgiadinhviet.app.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class EventWithDetails(
    @Embedded val event: EventEntity,
    @Relation(parentColumn = "categoryId", entityColumn = "id") val category: EventCategoryEntity?,
    @Relation(parentColumn = "id", entityColumn = "eventId") val reminders: List<ReminderEntity>,
    @Relation(parentColumn = "id", entityColumn = "eventId") val exceptions: List<EventExceptionEntity>,
)

@Dao
interface EventDao {
    @Transaction
    @Query("SELECT * FROM events ORDER BY month, day")
    fun observeAll(): Flow<List<EventWithDetails>>

    @Transaction
    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getById(id: String): EventWithDetails?

    @Transaction
    @Query("SELECT * FROM events WHERE memberId = :memberId")
    fun observeByMember(memberId: String): Flow<List<EventWithDetails>>

    @Transaction
    @Query("SELECT * FROM events WHERE id IN (SELECT eventId FROM event_members WHERE memberId = :memberId)")
    fun observeLinkedToMember(memberId: String): Flow<List<EventWithDetails>>

    @Transaction
    @Query("SELECT * FROM events")
    suspend fun getAllOnce(): List<EventWithDetails>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: EventEntity)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM events WHERE memberId = :memberId")
    suspend fun getEventsByMember(memberId: String): List<EventEntity>

    @Query("UPDATE events SET memberId = NULL WHERE memberId = :memberId")
    suspend fun detachMember(memberId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE eventId = :eventId")
    suspend fun deleteReminders(eventId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertException(exception: EventExceptionEntity)

    @Query("DELETE FROM event_exceptions WHERE eventId = :eventId AND originalEpochDay = :epochDay")
    suspend fun deleteException(eventId: String, epochDay: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: EventCategoryEntity)

    @Query("SELECT * FROM event_categories ORDER BY isDefault DESC, name")
    fun observeCategories(): Flow<List<EventCategoryEntity>>

    @Query("SELECT * FROM event_categories")
    suspend fun getCategoriesOnce(): List<EventCategoryEntity>

    @Query("DELETE FROM event_categories")
    suspend fun clearCategories()

    @Query("DELETE FROM events")
    suspend fun clearEvents()

    @Query("DELETE FROM event_members")
    suspend fun clearEventMembers()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventMembers(items: List<EventMemberEntity>)
}

@Dao
interface FamilyDao {
    @Query("SELECT * FROM family_members ORDER BY fullName")
    fun observeMembers(): Flow<List<FamilyMemberEntity>>

    @Query("SELECT * FROM family_members WHERE id = :id")
    suspend fun getMember(id: String): FamilyMemberEntity?

    @Query("SELECT * FROM family_members")
    suspend fun getMembersOnce(): List<FamilyMemberEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMember(member: FamilyMemberEntity)

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteMember(id: String)

    @Query("SELECT * FROM family_relationships")
    fun observeRelationships(): Flow<List<FamilyRelationshipEntity>>

    @Query("SELECT * FROM family_relationships")
    suspend fun getRelationshipsOnce(): List<FamilyRelationshipEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRelationship(relationship: FamilyRelationshipEntity)

    @Query("DELETE FROM family_relationships WHERE id = :id")
    suspend fun deleteRelationship(id: String)

    @Query("DELETE FROM family_members")
    suspend fun clearMembers()

    @Query("DELETE FROM family_relationships")
    suspend fun clearRelationships()
}

@Dao
interface MiscDao {
    @Query("SELECT * FROM widget_configs WHERE widgetId = :widgetId")
    suspend fun getWidgetConfig(widgetId: String): WidgetConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWidgetConfig(config: WidgetConfigEntity)

    @Query("SELECT * FROM personal_notes WHERE date = :date ORDER BY updatedAt DESC")
    fun observeNotes(date: String): Flow<List<PersonalNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: PersonalNoteEntity)

    @Query("DELETE FROM personal_notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("SELECT * FROM personal_notes")
    suspend fun getNotesOnce(): List<PersonalNoteEntity>

    @Query("SELECT * FROM app_content")
    suspend fun getContentOnce(): List<AppContentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContent(content: List<AppContentEntity>)
}
