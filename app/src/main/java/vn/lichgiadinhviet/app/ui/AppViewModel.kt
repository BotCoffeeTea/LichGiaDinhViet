package vn.lichgiadinhviet.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import vn.lichgiadinhviet.app.data.local.EventCategoryEntity
import vn.lichgiadinhviet.app.data.local.EventEntity
import vn.lichgiadinhviet.app.data.local.EventExceptionEntity
import vn.lichgiadinhviet.app.data.local.EventWithDetails
import vn.lichgiadinhviet.app.data.local.FamilyMemberEntity
import vn.lichgiadinhviet.app.data.local.FamilyRelationshipEntity
import vn.lichgiadinhviet.app.data.local.ReminderEntity
import vn.lichgiadinhviet.app.data.repository.AppSettings
import vn.lichgiadinhviet.app.data.repository.EventRepository
import vn.lichgiadinhviet.app.data.repository.FamilyRepository
import vn.lichgiadinhviet.app.data.repository.SettingsRepository
import vn.lichgiadinhviet.app.data.repository.ThemeMode
import vn.lichgiadinhviet.app.reminder.ReminderScheduler
import vn.lichgiadinhviet.calendar.VietnameseCalendarEngine
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val familyRepository: FamilyRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
    val engine: VietnameseCalendarEngine,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
    val events: StateFlow<List<EventWithDetails>> = eventRepository.events
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val categories: StateFlow<List<EventCategoryEntity>> = eventRepository.categories
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val members: StateFlow<List<FamilyMemberEntity>> = familyRepository.members
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val relationships: StateFlow<List<FamilyRelationshipEntity>> = familyRepository.relationships
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch { eventRepository.ensureDefaultCategories() }
    }

    fun saveEvent(event: EventEntity, reminders: List<ReminderEntity>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            eventRepository.save(event, reminders)
            reminderScheduler.rescheduleAll()
            onDone()
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            eventRepository.delete(eventId)
            reminderScheduler.rescheduleAll()
        }
    }

    suspend fun getEvent(id: String): EventWithDetails? = eventRepository.getById(id)
    suspend fun getCategoriesOnce(): List<EventCategoryEntity> = eventRepository.getCategoriesOnce()

    fun saveException(exception: EventExceptionEntity) {
        viewModelScope.launch {
            eventRepository.saveException(exception)
            reminderScheduler.rescheduleAll()
        }
    }

    fun deleteException(eventId: String, epochDay: Long) {
        viewModelScope.launch {
            eventRepository.deleteException(eventId, epochDay)
            reminderScheduler.rescheduleAll()
        }
    }

    fun saveMember(member: FamilyMemberEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            familyRepository.saveMember(member)
            onDone()
        }
    }

    fun deleteMember(memberId: String, deleteLinkedEvents: Boolean, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            familyRepository.deleteMember(memberId, deleteLinkedEvents)
            reminderScheduler.rescheduleAll()
            onDone()
        }
    }

    suspend fun getMember(id: String): FamilyMemberEntity? = familyRepository.getMember(id)
    suspend fun getMembersOnce(): List<FamilyMemberEntity> = familyRepository.getMembersOnce()
    suspend fun getRelationshipsOnce(): List<FamilyRelationshipEntity> = familyRepository.getRelationshipsOnce()

    fun saveRelationship(memberAId: String, memberBId: String, type: String) {
        viewModelScope.launch {
            familyRepository.saveRelationship(
                FamilyRelationshipEntity(
                    id = java.util.UUID.randomUUID().toString(),
                    memberAId = memberAId,
                    memberBId = memberBId,
                    relationshipType = type,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun deleteRelationship(id: String) {
        viewModelScope.launch { familyRepository.deleteRelationship(id) }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setShowLunar(v: Boolean) = viewModelScope.launch { settingsRepository.setShowLunar(v) }
    fun setShowCanChi(v: Boolean) = viewModelScope.launch { settingsRepository.setShowCanChi(v) }
    fun setShowHoangDao(v: Boolean) = viewModelScope.launch { settingsRepository.setShowHoangDao(v) }
    fun setShowSolarTerms(v: Boolean) = viewModelScope.launch { settingsRepository.setShowSolarTerms(v) }
    fun setShowHolidays(v: Boolean) = viewModelScope.launch { settingsRepository.setShowHolidays(v) }
    fun setShowEvents(v: Boolean) = viewModelScope.launch { settingsRepository.setShowEvents(v) }
    fun setReminderTime(hour: Int, minute: Int) = viewModelScope.launch { settingsRepository.setReminderTime(hour, minute) }
    fun setWidgetTheme(theme: String) = viewModelScope.launch { settingsRepository.setWidgetTheme(theme) }
    fun setWidgetShowLunar(v: Boolean) = viewModelScope.launch { settingsRepository.setWidgetShowLunar(v) }
    fun setWidgetShowHoangDao(v: Boolean) = viewModelScope.launch { settingsRepository.setWidgetShowHoangDao(v) }
    fun setWidgetShowEvents(v: Boolean) = viewModelScope.launch { settingsRepository.setWidgetShowEvents(v) }

    fun rescheduleReminders(onDone: (Int) -> Unit = {}) {
        viewModelScope.launch { onDone(reminderScheduler.rescheduleAll()) }
    }
}
