package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "life_builder_prefs")

data class UserPrefs(
    val language: AppLanguage = AppLanguage.EN,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val cardOfDayMode: CardOfDayMode = CardOfDayMode.DAILY_OVERVIEW,
    val hasEnteredApp: Boolean = false,
    val userName: String = "Nadia",
    val timeZone: String = "Africa/Casablanca",
    val notificationsEnabled: Boolean = true,
    val moduleHealthEnabled: Boolean = true,
    val modulePrayerEnabled: Boolean = false,
    val moduleFinanceEnabled: Boolean = true,
    val prayerCity: String = "Casablanca",
    val monthlyBudget: Double = 1400.0,
    val xpTotal: Int = 120,
    val quizBestScore: Int = 0
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CARD_OF_DAY = stringPreferencesKey("card_of_day")
        val HAS_ENTERED = booleanPreferencesKey("has_entered")
        val USER_NAME = stringPreferencesKey("user_name")
        val TIME_ZONE = stringPreferencesKey("time_zone")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val MODULE_HEALTH = booleanPreferencesKey("module_health_enabled")
        val MODULE_PRAYER = booleanPreferencesKey("module_prayer_enabled")
        val MODULE_FINANCE = booleanPreferencesKey("module_finance_enabled")
        val PRAYER_CITY = stringPreferencesKey("prayer_city")
        val MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")
        val XP_TOTAL = intPreferencesKey("xp_total")
        val QUIZ_BEST = intPreferencesKey("quiz_best_score")
    }

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { p ->
        UserPrefs(
            language = AppLanguage.fromCode(p[Keys.LANGUAGE] ?: AppLanguage.EN.code),
            themeMode = p[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.LIGHT,
            cardOfDayMode = p[Keys.CARD_OF_DAY]?.let { runCatching { CardOfDayMode.valueOf(it) }.getOrNull() } ?: CardOfDayMode.DAILY_OVERVIEW,
            hasEnteredApp = p[Keys.HAS_ENTERED] ?: false,
            userName = p[Keys.USER_NAME] ?: "Nadia",
            timeZone = p[Keys.TIME_ZONE] ?: "Africa/Casablanca",
            notificationsEnabled = p[Keys.NOTIFICATIONS] ?: true,
            moduleHealthEnabled = p[Keys.MODULE_HEALTH] ?: true,
            modulePrayerEnabled = p[Keys.MODULE_PRAYER] ?: false,
            moduleFinanceEnabled = p[Keys.MODULE_FINANCE] ?: true,
            prayerCity = p[Keys.PRAYER_CITY] ?: "Casablanca",
            monthlyBudget = p[Keys.MONTHLY_BUDGET] ?: 1400.0,
            xpTotal = p[Keys.XP_TOTAL] ?: 120,
            quizBestScore = p[Keys.QUIZ_BEST] ?: 0
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCardOfDayMode(mode: CardOfDayMode) {
        context.dataStore.edit { it[Keys.CARD_OF_DAY] = mode.name }
    }

    suspend fun setHasEnteredApp(entered: Boolean) {
        context.dataStore.edit { it[Keys.HAS_ENTERED] = entered }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifEmpty { "Nadia" } }
    }

    suspend fun setTimeZone(tz: String) {
        context.dataStore.edit { it[Keys.TIME_ZONE] = tz.trim().ifEmpty { "UTC" } }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setModuleHealthEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MODULE_HEALTH] = enabled }
    }

    suspend fun setModulePrayerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MODULE_PRAYER] = enabled }
    }

    suspend fun setModuleFinanceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MODULE_FINANCE] = enabled }
    }

    suspend fun setPrayerCity(city: String) {
        context.dataStore.edit { it[Keys.PRAYER_CITY] = city.trim() }
    }

    suspend fun setMonthlyBudget(amount: Double) {
        context.dataStore.edit { it[Keys.MONTHLY_BUDGET] = amount.coerceAtLeast(0.0) }
    }

    suspend fun addXp(delta: Int) {
        context.dataStore.edit { p ->
            val current = p[Keys.XP_TOTAL] ?: 120
            p[Keys.XP_TOTAL] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun setXpTotal(xp: Int) {
        context.dataStore.edit { it[Keys.XP_TOTAL] = xp.coerceAtLeast(0) }
    }

    suspend fun updateQuizBestScore(score: Int) {
        context.dataStore.edit { p ->
            val current = p[Keys.QUIZ_BEST] ?: 0
            if (score > current) p[Keys.QUIZ_BEST] = score
        }
    }

    suspend fun resetDemoPrefs() {
        context.dataStore.edit { p ->
            p[Keys.CARD_OF_DAY] = CardOfDayMode.DAILY_OVERVIEW.name
            p[Keys.MONTHLY_BUDGET] = 1400.0
            p[Keys.XP_TOTAL] = 120
            p[Keys.QUIZ_BEST] = 0
        }
    }
}
