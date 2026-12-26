package io.github.leoglez10.sencillo.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.CallLog
import android.telecom.TelecomManager
import android.telephony.TelephonyManager

/** Digits, the service keys and a leading plus. Anything after a pause is an extension and is dropped. */
fun cleanNumber(raw: String): String {
    val number = raw.substringBefore(',').substringBefore(';').filter { it in "0123456789+*#" }
    return number.take(1) + number.drop(1).replace("+", "")
}

/** Letters are refused: dropping them in silence would dial a different number. */
fun isCallable(raw: String): Boolean = raw.none { it.isLetter() } && cleanNumber(raw).count { it.isDigit() } >= 2

fun canCallDirectly(context: Context): Boolean =
    context.checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED

/**
 * Hands the call to the phone's own app. Android lets only the system dialer call emergency
 * numbers, so those always open it with the number already written.
 */
fun placeCall(context: Context, number: String): Boolean {
    val uri = Uri.fromParts("tel", cleanNumber(number), null)
    val direct = canCallDirectly(context) && !isEmergency(context, cleanNumber(number))
    return direct && context.tryStart(Intent(Intent.ACTION_CALL, uri)) ||
        context.tryStart(Intent(Intent.ACTION_DIAL, uri))
}

// When the phone cannot tell, treat the number as an emergency: the dialer accepts any number.
private fun isEmergency(context: Context, number: String): Boolean = runCatching {
    context.getSystemService(TelephonyManager::class.java).isEmergencyNumber(number)
}.getOrDefault(true)

/**
 * Asks the phone's own dialer by name, because Google Contacts also claims the call log and then
 * closes without showing anything. The dialer starts clean, or it could come back with an old
 * number written.
 */
fun openRecentCalls(context: Context): Boolean {
    val dialer = context.getSystemService(TelecomManager::class.java)?.defaultDialerPackage
    val log = Intent(Intent.ACTION_VIEW).setDataAndType(CallLog.Calls.CONTENT_URI, CallLog.Calls.CONTENT_TYPE)
    return listOf(log, Intent(Intent.ACTION_CALL_BUTTON), Intent(Intent.ACTION_DIAL)).any {
        context.tryStart(it.setPackage(dialer).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }
}

fun Context.tryStart(intent: Intent): Boolean =
    runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
