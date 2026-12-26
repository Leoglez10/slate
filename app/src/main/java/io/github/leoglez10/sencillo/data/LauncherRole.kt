package io.github.leoglez10.sencillo.data

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

fun isDefaultLauncher(context: Context): Boolean =
    context.getSystemService(RoleManager::class.java)
        ?.isRoleHeld(RoleManager.ROLE_HOME) == true

fun requestDefaultLauncherIntent(context: Context): Intent? =
    context.getSystemService(RoleManager::class.java)
        ?.takeIf { it.isRoleAvailable(RoleManager.ROLE_HOME) && !it.isRoleHeld(RoleManager.ROLE_HOME) }
        ?.createRequestRoleIntent(RoleManager.ROLE_HOME)


fun homeSettingsIntent(context: Context): Intent? =
    listOf(
        Intent(Settings.ACTION_HOME_SETTINGS),
        Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS),
        Intent(Settings.ACTION_SETTINGS)
    ).firstOrNull { it.resolveActivity(context.packageManager) != null }
        ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)