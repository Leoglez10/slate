package io.github.leoglez10.sencillo

import io.github.leoglez10.sencillo.data.checkPin
import io.github.leoglez10.sencillo.data.cleanNumber
import io.github.leoglez10.sencillo.data.formatDate
import io.github.leoglez10.sencillo.data.hashPin
import io.github.leoglez10.sencillo.data.isCallable
import io.github.leoglez10.sencillo.data.pickHandler
import io.github.leoglez10.sencillo.ui.pageSize
import java.util.GregorianCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LogicTest {

    @Test
    fun `numbers keep only what can be dialed`() {
        assertEquals("+525555550101", cleanNumber("+52 (55) 5555-0101"))
        assertEquals("5555550101", cleanNumber("55 5555 0101,,123"))
        assertEquals("525", cleanNumber("52+5"))
    }

    @Test
    fun `short service numbers are callable and empty ones are not`() {
        assertTrue(isCallable("911"))
        assertTrue(isCallable("*86"))
        assertFalse(isCallable("+"))
        assertFalse(isCallable("5"))
        assertFalse(isCallable("abc"))
        assertFalse(isCallable("1-800-FLORES"))
    }

    @Test
    fun `a PIN matches only itself and is never stored readable`() {
        val stored = hashPin("1234")
        assertTrue(checkPin("1234", stored))
        assertFalse(checkPin("4321", stored))
        assertFalse(checkPin("1234", ""))
        assertFalse(checkPin("1234", "damaged"))
        assertFalse("1234" in stored.substringAfter(':') && stored.length < 40)
        assertNotEquals(stored, hashPin("1234"))
    }

    @Test
    fun `the date is written in Spanish`() {
        assertEquals("Sábado 26 de diciembre", formatDate(GregorianCalendar(2026, 11, 26).time))
    }

    @Test
    fun `a page shows everything that fits, and leaves room for the button when it does not`() {
        assertEquals(4, pageSize(count = 4, available = 446, item = 104, gap = 10, button = 72))
        assertEquals(3, pageSize(count = 5, available = 446, item = 104, gap = 10, button = 72))
        assertEquals(1, pageSize(count = 5, available = 50, item = 104, gap = 10, button = 72))
    }

    @Test
    fun `the default app is the system choice, then the first one installed`() {
        val installed = setOf("cam.one", "cam.two")
        assertEquals("cam.two", pickHandler("cam.two", listOf("cam.one", "cam.two"), installed))
        assertEquals("cam.one", pickHandler("android", listOf("ghost", "cam.one"), installed))
        assertNull(pickHandler(null, listOf("ghost"), installed))
    }
}
