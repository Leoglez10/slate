package io.github.leoglez10.sencillo.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.provider.MediaStore

/** WhatsApp, camera and gallery: what "Más opciones" shows until someone chooses the apps. */
fun defaultApps(context: Context, installed: List<AppInfo>): Set<String> {
    val mine = installed.filter { it.user == Process.myUserHandle() }.associateBy { it.packageName }
    val pm = context.packageManager
    fun handler(intent: Intent, vararg known: String): String? = pickHandler(
        pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName,
        pm.queryIntentActivities(intent, 0).map { it.activityInfo.packageName } + known,
        mine.keys
    )
    return setOfNotNull(
        "com.whatsapp",
        handler(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)),
        handler(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_GALLERY),
            "com.google.android.apps.photos"
        )
    ).mapNotNull { mine[it]?.key }.toSet()
}

/** The system's own choice when it is a real app, otherwise the first candidate installed. */
internal fun pickHandler(resolved: String?, candidates: List<String>, installed: Set<String>): String? =
    (listOfNotNull(resolved) + candidates).firstOrNull { it in installed }
