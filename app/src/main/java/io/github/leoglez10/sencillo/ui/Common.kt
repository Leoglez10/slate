package io.github.leoglez10.sencillo.ui

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leoglez10.sencillo.R
import io.github.leoglez10.sencillo.data.loadPhoto

val LocalHaptics = staticCompositionLocalOf { true }

/** When the current screen appeared, so a trembling second tap does not press whatever is now under the finger. */
val LocalShownAt = compositionLocalOf { 0L }
const val SETTLE_MILLIS = 500L

@Composable
fun guardedClick(onClick: () -> Unit): () -> Unit {
    val feedback = LocalHapticFeedback.current
    val haptics = LocalHaptics.current
    val shownAt = LocalShownAt.current
    return {
        if (SystemClock.uptimeMillis() - shownAt >= SETTLE_MILLIS) {
            if (haptics) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        }
    }
}

@Composable
fun Screen(title: String?, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (title != null) ScreenTitle(title)
        content()
    }
}

@Composable
fun ScreenTitle(text: String) {
    Text(
        text, Modifier.semantics { heading() },
        fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
    )
}

/** The one button shape of the app: a big bordered surface around whatever [content] draws. */
@Composable
fun Tile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    onColor: Color = MaterialTheme.colorScheme.onSurface,
    line: Color = MaterialTheme.colorScheme.outline,
    radius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = guardedClick(onClick),
        modifier = modifier.semantics { role = Role.Button },
        shape = RoundedCornerShape(radius),
        color = color,
        contentColor = onColor,
        border = BorderStroke(2.dp, line),
        content = content
    )
}

@Composable
fun BigButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    minHeight: Dp = 72.dp,
    fontSize: TextUnit = 22.sp,
    stacked: Boolean = false,
    color: Color = MaterialTheme.colorScheme.surface,
    onColor: Color = MaterialTheme.colorScheme.onSurface,
    line: Color = MaterialTheme.colorScheme.outline
) {
    Tile(onClick, modifier.heightIn(min = minHeight), color, onColor, line) {
        val label = @Composable {
            Text(text, fontSize = fontSize, lineHeight = fontSize * 1.2f, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        }
        val picture = @Composable { if (icon != null) Icon(icon, null, Modifier.size(36.dp)) }
        if (stacked) {
            Column(
                Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { picture(); label() }
        } else {
            Row(
                Modifier.padding(PaddingValues(horizontal = 14.dp, vertical = 8.dp)),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) { picture(); label() }
        }
    }
}

@Composable
fun HomeButton(onHome: () -> Unit) {
    BigButton(
        stringResource(R.string.back_home), onHome, Modifier.fillMaxWidth(),
        icon = Icons.Default.Home, minHeight = 84.dp, fontSize = 24.sp
    )
}

@Composable
fun Avatar(name: String, photo: String, size: Dp) {
    val context = LocalContext.current
    // Keyed, or the previous face would stay beside a new name while the photo loads.
    val picture by key(photo) {
        produceState<ImageBitmap?>(null) { value = if (photo.isBlank()) null else context.loadPhoto(photo) }
    }
    Box(
        Modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        picture?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) } ?: Text(
            name.trim().take(1).uppercase(),
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = with(LocalDensity.current) { (size / 2).toSp() },
            fontWeight = FontWeight.Bold
        )
    }
}

/** A row with a picture, a large name and an optional icon at the end. */
@Composable
fun CardRow(name: String, height: Dp, onClick: () -> Unit, trailing: ImageVector? = null, picture: @Composable () -> Unit) {
    Tile(onClick, Modifier.fillMaxWidth().heightIn(min = height, max = height)) {
        Row(
            Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            picture()
            Text(
                name, Modifier.weight(1f), fontSize = 28.sp, lineHeight = 33.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            if (trailing != null) Icon(trailing, null, Modifier.size(36.dp))
        }
    }
}

/** A list without scrolling: what does not fit is reached with a large button that goes around. */
@Composable
fun <T> PagedCards(items: List<T>, moreLabel: String, modifier: Modifier = Modifier, card: @Composable (T, Dp) -> Unit) {
    var page by remember(items.size) { mutableIntStateOf(0) }
    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val cardHeight = maxOf(104.dp, with(density) { 66.sp.toDp() } + 16.dp)
        val buttonHeight = maxOf(72.dp, with(density) { 27.sp.toDp() } + 20.dp)
        val size = pageSize(items.size, maxHeight.value.toInt(), cardHeight.value.toInt() + 1, 10, buttonHeight.value.toInt() + 1)
        val pages = items.chunked(size)
        // A new page is a new screen for a trembling finger, and the button never moves from under it.
        val shownAt = if (page == 0) LocalShownAt.current else remember(page) { SystemClock.uptimeMillis() }
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CompositionLocalProvider(LocalShownAt provides shownAt) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pages.getOrNull(page % pages.size.coerceAtLeast(1))?.forEach { card(it, cardHeight) }
                }
            }
            if (pages.size > 1) {
                BigButton(
                    moreLabel, { page++ }, Modifier.fillMaxWidth(),
                    icon = Icons.Default.KeyboardArrowDown, minHeight = buttonHeight
                )
            }
        }
    }
}

/** How many cards fit in [available], leaving room for [button] only when they do not all fit. */
internal fun pageSize(count: Int, available: Int, item: Int, gap: Int, button: Int): Int {
    fun fits(space: Int) = ((space + gap) / (item + gap)).coerceAtLeast(1)
    val all = fits(available)
    return if (count <= all) all else fits(available - button - gap)
}
