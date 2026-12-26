package vn.lichgiadinhviet.app.data.repository

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import vn.lichgiadinhviet.app.data.local.AppDatabase
import vn.lichgiadinhviet.app.data.local.EventCategoryEntity
import vn.lichgiadinhviet.app.data.local.EventEntity
import vn.lichgiadinhviet.app.data.local.EventExceptionEntity
import vn.lichgiadinhviet.app.data.local.EventWithDetails
import vn.lichgiadinhviet.app.data.local.FamilyMemberEntity
import vn.lichgiadinhviet.app.data.local.FamilyRelationshipEntity
import vn.lichgiadinhviet.app.data.local.ReminderEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepository @Inject constructor(
    private val db: AppDatabase,
) {
    private val dao = db.eventDao()

    val events: Flow<List<EventWithDetails>> = dao.observeAll()
    val categories: Flow<List<EventCategoryEntity>> = dao.observeCategories()

    suspend fun ensureDefaultCategories() {
        if (dao.getCategoriesOnce().isEmpty()) {
            AppDatabase.DEFAULT_CATEGORIES.forEach { dao.upsertCategory(it) }
        }
    }

    suspend fun getAllOnce(): List<EventWithDetails> = dao.getAllOnce()
    suspend fun getById(id: String): EventWithDetails? = dao.getById(id)
    suspend fun getCategoriesOnce(): List<EventCategoryEntity> = dao.getCategoriesOnce()

    suspend fun save(event: EventEntity, reminders: List<ReminderEntity>) {
        db.withTransaction {
            dao.upsert(event)
            dao.deleteReminders(event.id)
            reminders.forEach { dao.upsertReminder(it) }
        }
    }

    suspend fun delete(eventId: String) = dao.delete(eventId)

    suspend fun saveException(exception: EventExceptionEntity) = dao.upsertException(exception)
    suspend fun deleteException(eventId: String, epochDay: Long) = dao.deleteException(eventId, epochDay)

    /**
     * Deletes a member. Linked events are never deleted silently: when
     * [deleteLinkedEvents] is true they are removed, otherwise they are only
     * detached from the member.
     */
    suspend fun deleteMember(memberId: String, deleteLinkedEvents: Boolean, familyDao: vn.lichgiadinhviet.app.data.local.FamilyDao) {
        db.withTransaction {
            val linked = dao.getEventsByMember(memberId)
            if (deleteLinkedEvents) {
                linked.forEach { dao.delete(it.id) }
            } else {
                dao.detachMember(memberId)
                dao.insertEventMembers(emptyList())
            }
            familyDao.deleteMember(memberId)
        }
    }
}

@Singleton
class FamilyRepository @Inject constructor(
    private val db: AppDatabase,
) {
    private val dao = db.familyDao()

    val members: Flow<List<FamilyMemberEntity>> = dao.observeMembers()
    val relationships: Flow<List<FamilyRelationshipEntity>> = dao.observeRelationships()

    suspend fun getMember(id: String): FamilyMemberEntity? = dao.getMember(id)
    suspend fun getMembersOnce(): List<FamilyMemberEntity> = dao.getMembersOnce()
    suspend fun getRelationshipsOnce(): List<FamilyRelationshipEntity> = dao.getRelationshipsOnce()
    suspend fun saveMember(member: FamilyMemberEntity) = dao.upsertMember(member)
    suspend fun saveRelationship(relationship: FamilyRelationshipEntity) = dao.upsertRelationship(relationship)
    suspend fun deleteRelationship(id: String) = dao.deleteRelationship(id)

    /** Deletes a member. Linked events are either deleted (explicit choice) or detached, never removed silently. */
    suspend fun deleteMember(memberId: String, deleteLinkedEvents: Boolean) {
        db.withTransaction {
            val eventDao = db.eventDao()
            val linked = eventDao.getEventsByMember(memberId)
            if (deleteLinkedEvents) linked.forEach { eventDao.delete(it.id) } else eventDao.detachMember(memberId)
            dao.deleteMember(memberId)
        }
    }
}
