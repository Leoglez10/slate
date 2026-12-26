package io.github.leoglez10.sencillo

import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.leoglez10.sencillo.data.Favorite
import io.github.leoglez10.sencillo.data.Look
import io.github.leoglez10.sencillo.data.Settings
import io.github.leoglez10.sencillo.data.TextSize
import io.github.leoglez10.sencillo.data.restored
import io.github.leoglez10.sencillo.data.toSettings
import io.github.leoglez10.sencillo.data.write
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsTest {

    private val custom = Settings(
        favorites = listOf(Favorite("1", "María \"Mari\"", "+525555550101", "a.webp"), Favorite("2", "José", "911")),
        apps = setOf("com.whatsapp:0"),
        moreOptions = false,
        textSize = TextSize.HUGE,
        look = Look.CONTRAST,
        confirmCalls = false,
        haptics = false,
        requirePin = false,
        pinHash = "salt:hash"
    )

    @Test
    fun `an empty store gives the original settings`() {
        assertEquals(Settings(), mutablePreferencesOf().toSettings())
    }

    @Test
    fun `everything written is read back`() {
        assertEquals(custom, mutablePreferencesOf().apply { write(custom) }.toSettings())
    }

    @Test
    fun `apps never chosen stay different from no apps chosen`() {
        assertNull(mutablePreferencesOf().apply { write(Settings()) }.toSettings().apps)
        assertEquals(emptySet<String>(), mutablePreferencesOf().apply { write(Settings(apps = emptySet())) }.toSettings().apps)
    }

    @Test
    fun `one unreadable favorite does not lose the others`() {
        val prefs = mutablePreferencesOf(
            stringPreferencesKey("favorites") to """[{"broken":1},{"id":"2","name":"José","number":"5555550102"}]"""
        )
        assertEquals(listOf(Favorite("2", "José", "5555550102")), prefs.toSettings().favorites)
    }

    @Test
    fun `unknown look and text size fall back to the original`() {
        val prefs = mutablePreferencesOf(
            stringPreferencesKey("look") to "NEON", stringPreferencesKey("text_size") to "TINY"
        )
        assertEquals(Settings(), prefs.toSettings())
    }

    @Test
    fun `restoring clears everything but the PIN`() {
        assertEquals(Settings(pinHash = "salt:hash"), custom.restored())
    }
}
