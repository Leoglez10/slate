package io.github.leoglez10.sencillo.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

// A damaged file must not leave the phone without a home screen, so it starts over instead of crashing.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "launcher_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

private val FAVORITES = stringPreferencesKey("favorites")
private val APPS = stringSetPreferencesKey("apps")
private val MORE_OPTIONS = booleanPreferencesKey("more_options")
private val TEXT_SIZE = stringPreferencesKey("text_size")
private val LOOK = stringPreferencesKey("look")
private val CONFIRM_CALLS = booleanPreferencesKey("confirm_calls")
private val HAPTICS = booleanPreferencesKey("haptics")
private val REQUIRE_PIN = booleanPreferencesKey("require_pin")
private val PIN_HASH = stringPreferencesKey("pin_hash")

/** [photo] is the name of a file kept by PhotoStore, or blank. */
data class Favorite(val id: String, val name: String, val number: String, val photo: String = "")

enum class TextSize(val scale: Float) { NORMAL(1f), LARGE(1.15f), HUGE(1.3f) }

enum class Look { LIGHT, DARK, CONTRAST }

data class Settings(
    val favorites: List<Favorite> = emptyList(),
    /** Keys of the apps shown under "Más opciones", or null while nobody has chosen them. */
    val apps: Set<String>? = null,
    val moreOptions: Boolean = true,
    val textSize: TextSize = TextSize.NORMAL,
    val look: Look = Look.LIGHT,
    val confirmCalls: Boolean = true,
    val haptics: Boolean = true,
    val requirePin: Boolean = true,
    val pinHash: String = ""
)

/** The original settings. The PIN stays, so restoring never leaves the settings unprotected. */
fun Settings.restored() = Settings(pinHash = pinHash)

fun Context.settingsFlow(): Flow<Settings> = dataStore.data.map { it.toSettings() }

suspend fun Context.updateSettings(change: (Settings) -> Settings) {
    dataStore.edit { it.write(change(it.toSettings())) }
}

internal fun Preferences.toSettings(): Settings {
    val original = Settings()
    return Settings(
        favorites = (this[FAVORITES] ?: "").readEntries({ Log.w("Sencillo", "Skipped an unreadable favorite") }) {
            Favorite(it.getString("id"), it.getString("name"), it.getString("number"), it.optString("photo"))
        },
        apps = this[APPS],
        moreOptions = this[MORE_OPTIONS] ?: original.moreOptions,
        textSize = TextSize.entries.find { it.name == this[TEXT_SIZE] } ?: original.textSize,
        look = Look.entries.find { it.name == this[LOOK] } ?: original.look,
        confirmCalls = this[CONFIRM_CALLS] ?: original.confirmCalls,
        haptics = this[HAPTICS] ?: original.haptics,
        requirePin = this[REQUIRE_PIN] ?: original.requirePin,
        pinHash = this[PIN_HASH] ?: original.pinHash
    )
}

internal fun MutablePreferences.write(settings: Settings) {
    this[FAVORITES] = JSONArray(settings.favorites.map {
        JSONObject().put("id", it.id).put("name", it.name).put("number", it.number).put("photo", it.photo)
    }).toString()
    if (settings.apps == null) remove(APPS) else this[APPS] = settings.apps
    this[MORE_OPTIONS] = settings.moreOptions
    this[TEXT_SIZE] = settings.textSize.name
    this[LOOK] = settings.look.name
    this[CONFIRM_CALLS] = settings.confirmCalls
    this[HAPTICS] = settings.haptics
    this[REQUIRE_PIN] = settings.requirePin
    this[PIN_HASH] = settings.pinHash
}

private fun <T> String.readEntries(onSkip: () -> Unit, read: (JSONObject) -> T): List<T> {
    if (isBlank()) return emptyList()
    val arr = try {
        JSONArray(this)
    } catch (_: Exception) {
        onSkip()
        return emptyList()
    }
    return (0 until arr.length()).mapNotNull { i ->
        try {
            read(arr.getJSONObject(i))
        } catch (_: Exception) {
            onSkip()
            null
        }
    }
}
