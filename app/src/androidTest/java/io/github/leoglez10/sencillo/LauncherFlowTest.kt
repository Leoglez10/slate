package io.github.leoglez10.sencillo

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.leoglez10.sencillo.data.Favorite
import io.github.leoglez10.sencillo.data.Settings
import io.github.leoglez10.sencillo.data.TextSize
import io.github.leoglez10.sencillo.data.hashPin
import io.github.leoglez10.sencillo.data.settingsFlow
import io.github.leoglez10.sencillo.data.updateSettings
import io.github.leoglez10.sencillo.ui.SETTLE_MILLIS
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The paths a person follows. No test gets as far as placing a call. */
@RunWith(AndroidJUnit4::class)
class LauncherFlowTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private fun set(settings: Settings) {
        runBlocking { rule.activity.updateSettings { settings } }
        rule.waitForIdle()
    }

    private fun stored() = runBlocking { rule.activity.settingsFlow().first() }

    private fun button(text: String) = rule.onNode(hasText(text) and hasClickAction())

    private fun tap(text: String) {
        rule.waitUntil(5_000) { rule.onAllNodes(hasText(text) and hasClickAction()).fetchSemanticsNodes().isNotEmpty() }
        Thread.sleep(SETTLE_MILLIS + 50)
        button(text).performClick()
        rule.waitForIdle()
    }

    private fun type(digits: String) = digits.forEach { tap("$it") }

    @Before
    fun originalSettings() = set(Settings())

    @Test
    fun theCallButtonFillsMostOfTheScreen() {
        val screen = rule.onRoot().getUnclippedBoundsInRoot()
        val call = button("LLAMAR").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue((call.width * call.height.value).value > (screen.width * screen.height.value).value / 2)
    }

    @Test
    fun aFamilyMemberAddsAFavoriteAndItCanBeCalled() {
        tap("Más opciones")
        tap("Ajustes para familiares")
        type("1234")
        type("1234")
        button("Agregar contacto").performScrollTo()
        tap("Agregar contacto")
        rule.onNode(hasSetTextAction() and hasText("Nombre")).performScrollTo().performTextInput("María")
        rule.onNode(hasSetTextAction() and hasText("Número de teléfono")).performScrollTo().performTextInput("55 5555 0101")
        button("Guardar").performScrollTo()
        tap("Guardar")
        rule.waitUntil(5_000) { stored().favorites.isNotEmpty() }
        assertEquals("55 5555 0101", stored().favorites.single().number)

        tap("Volver al inicio")
        tap("LLAMAR")
        tap("María")
        rule.onNodeWithText("¿Llamar a María?").assertIsDisplayed()
        tap("NO, VOLVER")
        button("LLAMAR").assertIsDisplayed()
    }

    @Test
    fun onlyTheRightPinOpensTheSettings() {
        set(Settings(pinHash = hashPin("1234")))
        tap("Más opciones")
        tap("Ajustes para familiares")
        type("9999")
        rule.onNodeWithText("PIN incorrecto").assertIsDisplayed()
        type("1234")
        rule.onNodeWithText("Contactos favoritos").assertExists()
    }

    @Test
    fun withoutThePinTheOwnerStillReachesTheSystem() {
        set(Settings(pinHash = hashPin("1234")))
        tap("Más opciones")
        tap("Ajustes para familiares")
        tap("Olvidé el PIN")
        button("Cambiar la aplicación de inicio").assertIsDisplayed()
        button("Información de Sencillo").assertIsDisplayed()
    }

    @Test
    fun hidingMoreOptionsKeepsTheSettingsReachable() {
        set(Settings(moreOptions = false, requirePin = false))
        tap("Ajustes")
        rule.onNodeWithText("Mostrar «Más opciones»").performScrollTo().assertIsOff()
    }

    @Test
    fun aDialedNumberIsConfirmedBeforeCalling() {
        tap("LLAMAR")
        tap("Marcar número")
        type("5551")
        tap("Borrar")
        tap("Llamar")
        rule.onNodeWithText("¿Llamar a 555?").assertIsDisplayed()
    }

    @Test
    fun everyFavoriteIsReachableWithoutScrolling() {
        set(Settings(favorites = (1..9).map { Favorite("$it", "Persona $it", "555555010$it") }, textSize = TextSize.HUGE))
        tap("LLAMAR")
        rule.onNode(hasScrollAction()).assertDoesNotExist()
        val seen = mutableSetOf<Int>()
        repeat(9) {
            seen += (1..9).filter { rule.onAllNodes(hasText("Persona $it")).fetchSemanticsNodes().isNotEmpty() }
            tap("Ver más contactos")
        }
        assertEquals((1..9).toSet(), seen)
        button("Volver al inicio").assertIsDisplayed()
    }

    @Test
    fun aTremblingSecondTapDoesNotPressTheNextScreen() {
        set(Settings(favorites = listOf(Favorite("1", "María", "5555550101"))))
        tap("LLAMAR")
        button("María").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("¿A quién quiere llamar?").assertIsDisplayed()
    }

    @Test
    fun aTremblingSecondTapDoesNotCallSomeoneFromTheNextPage() {
        set(Settings(favorites = (1..9).map { Favorite("$it", "Persona $it", "555555010$it") }))
        tap("LLAMAR")
        val more = button("Ver más contactos").getUnclippedBoundsInRoot()
        tap("Ver más contactos")
        rule.onAllNodes(hasText("Persona", substring = true) and hasClickAction())[0].performClick()
        rule.waitForIdle()
        rule.onNodeWithText("¿A quién quiere llamar?").assertIsDisplayed()
        repeat(4) {
            assertEquals(more, button("Ver más contactos").getUnclippedBoundsInRoot())
            tap("Ver más contactos")
        }
    }
}
