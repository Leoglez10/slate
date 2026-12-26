package io.github.leoglez10.sencillo.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leoglez10.sencillo.R
import io.github.leoglez10.sencillo.data.Favorite
import io.github.leoglez10.sencillo.data.isCallable

private const val MAX_DIGITS = 15

@Composable
fun CallScreen(
    favorites: List<Favorite>,
    onFavorite: (Favorite) -> Unit,
    onDial: () -> Unit,
    onRecents: () -> Unit,
    onHome: () -> Unit
) = Screen(stringResource(R.string.who_to_call)) {
    if (favorites.isEmpty()) {
        Message(stringResource(R.string.no_favorites), Modifier.weight(1f))
    } else {
        PagedCards(favorites, stringResource(R.string.more_contacts), Modifier.weight(1f)) { favorite, height ->
            CardRow(favorite.name, height, { onFavorite(favorite) }, trailing = Icons.Default.Call) {
                Avatar(favorite.name, favorite.photo, 80.dp)
            }
        }
    }
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BigButton(
            stringResource(R.string.dial_number), onDial, Modifier.weight(1f).fillMaxHeight(),
            icon = ImageVector.vectorResource(R.drawable.ic_keypad), fontSize = 20.sp, stacked = true
        )
        BigButton(
            stringResource(R.string.recent_calls), onRecents, Modifier.weight(1f).fillMaxHeight(),
            icon = ImageVector.vectorResource(R.drawable.ic_history), fontSize = 20.sp, stacked = true
        )
    }
    HomeButton(onHome)
}

@Composable
fun ConfirmScreen(target: Favorite, onYes: () -> Unit, onNo: () -> Unit) = Screen(title = null) {
    Column(
        Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (target.name != target.number) Avatar(target.name, target.photo, 200.dp)
        ScreenTitle(stringResource(R.string.confirm_call, target.name))
    }
    BigButton(
        stringResource(R.string.confirm_yes), onYes, Modifier.fillMaxWidth(), Icons.Default.Call, 110.dp, 30.sp,
        color = MaterialTheme.colorScheme.primary, onColor = MaterialTheme.colorScheme.onPrimary,
        line = MaterialTheme.colorScheme.primary
    )
    BigButton(
        stringResource(R.string.confirm_no), onNo, Modifier.fillMaxWidth(), Icons.Default.Close, 110.dp, 30.sp,
        color = MaterialTheme.colorScheme.error, onColor = MaterialTheme.colorScheme.onError,
        line = MaterialTheme.colorScheme.error
    )
}

@Composable
fun DialScreen(onCall: (String) -> Unit, onHome: () -> Unit) = Screen(stringResource(R.string.dial_title)) {
    var digits by remember { mutableStateOf("") }
    val empty = stringResource(R.string.dial_empty)
    val context = LocalContext.current
    // Read digit by digit, TalkBack would otherwise announce one enormous number.
    Readout(digits, if (digits.isEmpty()) empty else digits.toList().joinToString(" "))
    Keypad(
        Modifier.weight(1f),
        onDigit = { digits = (digits + it).take(MAX_DIGITS) },
        onErase = { digits = digits.dropLast(1) }
    ) {
        KeyTile({
            if (isCallable(digits)) onCall(digits) else Toast.makeText(context, R.string.number_invalid, Toast.LENGTH_LONG).show()
        }, primary = true) {
            Icon(Icons.Default.Call, null, Modifier.size(36.dp))
            KeyLabel(stringResource(R.string.dial_call))
        }
    }
    HomeButton(onHome)
}

@Composable
fun Message(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(text, fontSize = 24.sp, lineHeight = 30.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun Readout(text: String, description: String) {
    Box(Modifier.heightIn(min = 64.dp), contentAlignment = Alignment.Center) {
        Text(
            text,
            Modifier.semantics { contentDescription = description; liveRegion = LiveRegionMode.Polite },
            fontSize = with(LocalDensity.current) { 36.dp.toSp() }, fontWeight = FontWeight.Bold
        )
    }
}

/** Digits fill the space they are given; [last] is the key to the right of the zero. */
@Composable
fun Keypad(
    modifier: Modifier = Modifier,
    onDigit: (Char) -> Unit,
    onErase: () -> Unit,
    last: @Composable RowScope.() -> Unit
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("123", "456", "789", "0").forEach { digits ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (digits == "0") KeyTile(onErase) { KeyLabel(stringResource(R.string.erase)) }
                digits.forEach { digit ->
                    KeyTile({ onDigit(digit) }) {
                        Text("$digit", fontSize = with(LocalDensity.current) { 40.dp.toSp() }, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (digits == "0") last()
            }
        }
    }
}

@Composable
private fun RowScope.KeyTile(onClick: () -> Unit, primary: Boolean = false, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Tile(
        onClick, Modifier.weight(1f).fillMaxHeight(),
        color = if (primary) colors.primary else colors.surface,
        onColor = if (primary) colors.onPrimary else colors.onSurface,
        line = if (primary) colors.primary else colors.outline
    ) {
        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) { content() }
    }
}

@Composable
private fun KeyLabel(text: String) {
    Text(text, fontSize = with(LocalDensity.current) { 22.dp.toSp() }, fontWeight = FontWeight.SemiBold)
}
