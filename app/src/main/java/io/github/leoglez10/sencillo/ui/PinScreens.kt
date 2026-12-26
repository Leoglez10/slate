package io.github.leoglez10.sencillo.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leoglez10.sencillo.R
import io.github.leoglez10.sencillo.data.PIN_LENGTH
import io.github.leoglez10.sencillo.data.checkPin
import io.github.leoglez10.sencillo.data.hashPin
import io.github.leoglez10.sencillo.data.homeSettingsIntent
import io.github.leoglez10.sencillo.data.tryStart

/** Asks for the PIN in [stored]. */
@Composable
fun EnterPinScreen(stored: String, onUnlock: () -> Unit, onForgot: () -> Unit, onHome: () -> Unit) {
    var error by remember { mutableStateOf<Int?>(null) }
    PinPad(R.string.pin_enter, error, onHome, onForgot, onEdit = { error = null }) { pin ->
        if (checkPin(pin, stored)) onUnlock() else error = R.string.pin_wrong
    }
}

/** Asks for a new PIN twice and hands over its hash. */
@Composable
fun NewPinScreen(onCreated: (String) -> Unit, onHome: () -> Unit) {
    var first by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }
    PinPad(if (first.isEmpty()) R.string.pin_create else R.string.pin_repeat, error, onHome, onEdit = { error = null }) { pin ->
        when (first) {
            "" -> first = pin
            pin -> onCreated(hashPin(pin))
            else -> { first = ""; error = R.string.pin_mismatch }
        }
    }
}

@Composable
private fun PinPad(
    title: Int, error: Int?, onHome: () -> Unit, onForgot: (() -> Unit)? = null,
    onEdit: () -> Unit, onComplete: (String) -> Unit
) = Screen(stringResource(title)) {
    var digits by remember { mutableStateOf("") }
    Readout("●".repeat(digits.length) + "○".repeat(PIN_LENGTH - digits.length), stringResource(R.string.pin_progress, digits.length))
    if (error != null) {
        Text(
            stringResource(error), Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
            color = MaterialTheme.colorScheme.error, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
        )
    }
    Keypad(
        Modifier.weight(1f),
        onDigit = {
            onEdit()
            digits += it
            if (digits.length == PIN_LENGTH) onComplete(digits.also { digits = "" })
        },
        onErase = { digits = digits.dropLast(1) }
    ) { Spacer(Modifier.weight(1f).fillMaxHeight()) }
    if (onForgot != null) {
        BigButton(
            stringResource(R.string.pin_forgot), onForgot, Modifier.fillMaxWidth(), minHeight = 56.dp, fontSize = 20.sp,
            color = Color.Transparent, onColor = MaterialTheme.colorScheme.onBackground
        )
    }
    HomeButton(onHome)
}

/** Reached without the PIN: the phone's owner can always leave this launcher or start over. */
@Composable
fun RecoverScreen(onHome: () -> Unit) = Screen(stringResource(R.string.recover_title)) {
    val context = LocalContext.current
    Message(stringResource(R.string.recover_text), Modifier.weight(1f))
    BigButton(stringResource(R.string.change_home), { homeSettingsIntent(context)?.let(context::tryStart) }, Modifier.fillMaxWidth())
    BigButton(stringResource(R.string.app_info), {
        context.tryStart(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
    }, Modifier.fillMaxWidth())
    HomeButton(onHome)
}
