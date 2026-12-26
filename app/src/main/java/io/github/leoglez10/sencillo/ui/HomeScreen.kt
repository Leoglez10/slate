package io.github.leoglez10.sencillo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.leoglez10.sencillo.R
import io.github.leoglez10.sencillo.data.Battery
import io.github.leoglez10.sencillo.data.batteryFlow
import io.github.leoglez10.sencillo.data.formatDate
import io.github.leoglez10.sencillo.data.formatTime
import io.github.leoglez10.sencillo.data.minuteFlow
import java.util.Date

@Composable
fun HomeScreen(moreOptions: Boolean, onCall: () -> Unit, onMore: () -> Unit) = Screen(title = null) {
    Clock()
    Tile(
        onCall, Modifier.weight(1f).fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary, onColor = MaterialTheme.colorScheme.onPrimary,
        line = MaterialTheme.colorScheme.primary, radius = 36.dp
    ) {
        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Call, null, Modifier.size(170.dp))
            Text(
                stringResource(R.string.call),
                fontSize = with(LocalDensity.current) { 66.dp.toSp() },
                lineHeight = with(LocalDensity.current) { 78.dp.toSp() },
                fontWeight = FontWeight.ExtraBold, maxLines = 1
            )
        }
    }
    BigButton(
        stringResource(if (moreOptions) R.string.more_options else R.string.settings_short),
        onMore, Modifier.fillMaxWidth(), minHeight = 64.dp, color = Color.Transparent,
        onColor = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun Clock() {
    val context = LocalContext.current
    val now by produceState(Date()) { context.minuteFlow().collect { value = it } }
    val battery by produceState<Battery?>(null) { context.batteryFlow().collect { value = it } }
    Column(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { },
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicText(
            formatTime(context, now),
            style = TextStyle(MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 30.sp, maxFontSize = 72.sp)
        )
        Text(formatDate(now), fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        battery?.let { BatteryLine(it) }
    }
}

@Composable
private fun BatteryLine(battery: Battery) {
    val color = if (battery.low) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
    val text = when {
        battery.charging -> R.string.battery_charging
        battery.low -> R.string.battery_low
        else -> R.string.battery
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(ImageVector.vectorResource(R.drawable.ic_battery), null, Modifier.size(26.dp), tint = color)
        Text(
            stringResource(text, battery.percent), color = color, fontSize = 20.sp, lineHeight = 24.sp,
            fontWeight = if (battery.low) FontWeight.Bold else FontWeight.Normal
        )
    }
}
