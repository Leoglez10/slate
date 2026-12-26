package io.github.leoglez10.sencillo.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

private val Spanish = Locale.forLanguageTag("es-MX")

data class Battery(val percent: Int, val charging: Boolean) {
    val low get() = percent <= 20 && !charging
}

fun formatDate(date: Date): String =
    SimpleDateFormat("EEEE d 'de' MMMM", Spanish).format(date).replaceFirstChar { it.titlecase(Spanish) }

fun formatTime(context: Context, date: Date): String =
    SimpleDateFormat(if (DateFormat.is24HourFormat(context)) "H:mm" else "h:mm a", Spanish).format(date)

fun Context.minuteFlow(): Flow<Date> =
    broadcasts(Intent.ACTION_TIME_TICK, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED)
        .map { }
        .onStart { emit(Unit) }
        .map { Date() }

fun Context.batteryFlow(): Flow<Battery> = broadcasts(Intent.ACTION_BATTERY_CHANGED).map {
    val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    Battery(
        percent = it.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100 / scale,
        charging = it.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
    )
}

private fun Context.broadcasts(vararg actions: String): Flow<Intent> = callbackFlow {
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) { trySend(intent) }
    }
    val filter = IntentFilter().apply { actions.forEach(::addAction) }
    ContextCompat.registerReceiver(this@broadcasts, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    awaitClose { unregisterReceiver(receiver) }
}
