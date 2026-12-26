package vn.lichgiadinhviet.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

/** User-visible theme modes. */
enum class ThemeMode { HERITAGE, MINIMAL, DARK }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.HERITAGE,
    val showLunar: Boolean = true,
    val showCanChi: Boolean = true,
    val showHoangDao: Boolean = true,
    val showSolarTerms: Boolean = true,
    val showHolidays: Boolean = true,
    val showEvents: Boolean = true,
    val defaultReminderHour: Int = 8,
    val defaultReminderMinute: Int = 0,
    val widgetTheme: String = "heritage",
    val widgetShowLunar: Boolean = true,
    val widgetShowHoangDao: Boolean = true,
    val widgetShowEvents: Boolean = true,
)

@Singleton
class SettingsRepository @Inject constructor(private val context: Context) {
    private object Keys {
        val themeMode = stringPreferencesKey("theme_mode")
        val showLunar = booleanPreferencesKey("show_lunar")
        val showCanChi = booleanPreferencesKey("show_can_chi")
        val showHoangDao = booleanPreferencesKey("show_hoang_dao")
        val showSolarTerms = booleanPreferencesKey("show_solar_terms")
        val showHolidays = booleanPreferencesKey("show_holidays")
        val showEvents = booleanPreferencesKey("show_events")
        val reminderHour = intPreferencesKey("default_reminder_hour")
        val reminderMinute = intPreferencesKey("default_reminder_minute")
        val widgetTheme = stringPreferencesKey("widget_theme")
        val widgetShowLunar = booleanPreferencesKey("widget_show_lunar")
        val widgetShowHoangDao = booleanPreferencesKey("widget_show_hoang_dao")
        val widgetShowEvents = booleanPreferencesKey("widget_show_events")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p -> p.toSettings() }

    private fun Preferences.toSettings(): AppSettings = AppSettings(
        themeMode = runCatching { ThemeMode.valueOf(this[Keys.themeMode] ?: ThemeMode.HERITAGE.name) }.getOrDefault(ThemeMode.HERITAGE),
        showLunar = this[Keys.showLunar] ?: true,
        showCanChi = this[Keys.showCanChi] ?: true,
        showHoangDao = this[Keys.showHoangDao] ?: true,
        showSolarTerms = this[Keys.showSolarTerms] ?: true,
        showHolidays = this[Keys.showHolidays] ?: true,
        showEvents = this[Keys.showEvents] ?: true,
        defaultReminderHour = this[Keys.reminderHour] ?: 8,
        defaultReminderMinute = this[Keys.reminderMinute] ?: 0,
        widgetTheme = this[Keys.widgetTheme] ?: "heritage",
        widgetShowLunar = this[Keys.widgetShowLunar] ?: true,
        widgetShowHoangDao = this[Keys.widgetShowHoangDao] ?: true,
        widgetShowEvents = this[Keys.widgetShowEvents] ?: true,
    )

    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.themeMode] = mode.name }
    suspend fun setShowLunar(v: Boolean) = context.dataStore.edit { it[Keys.showLunar] = v }
    suspend fun setShowCanChi(v: Boolean) = context.dataStore.edit { it[Keys.showCanChi] = v }
    suspend fun setShowHoangDao(v: Boolean) = context.dataStore.edit { it[Keys.showHoangDao] = v }
    suspend fun setShowSolarTerms(v: Boolean) = context.dataStore.edit { it[Keys.showSolarTerms] = v }
    suspend fun setShowHolidays(v: Boolean) = context.dataStore.edit { it[Keys.showHolidays] = v }
    suspend fun setShowEvents(v: Boolean) = context.dataStore.edit { it[Keys.showEvents] = v }
    suspend fun setReminderTime(hour: Int, minute: Int) = context.dataStore.edit {
        it[Keys.reminderHour] = hour
        it[Keys.reminderMinute] = minute
    }
    suspend fun setWidgetTheme(theme: String) = context.dataStore.edit { it[Keys.widgetTheme] = theme }
    suspend fun setWidgetShowLunar(v: Boolean) = context.dataStore.edit { it[Keys.widgetShowLunar] = v }
    suspend fun setWidgetShowHoangDao(v: Boolean) = context.dataStore.edit { it[Keys.widgetShowHoangDao] = v }
    suspend fun setWidgetShowEvents(v: Boolean) = context.dataStore.edit { it[Keys.widgetShowEvents] = v }
}
