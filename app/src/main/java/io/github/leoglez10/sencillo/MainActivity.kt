package io.github.leoglez10.sencillo

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import io.github.leoglez10.sencillo.data.AppInfo
import io.github.leoglez10.sencillo.data.Favorite
import io.github.leoglez10.sencillo.data.Settings
import io.github.leoglez10.sencillo.data.defaultApps
import io.github.leoglez10.sencillo.data.launchApp
import io.github.leoglez10.sencillo.data.loadApps
import io.github.leoglez10.sencillo.data.openRecentCalls
import io.github.leoglez10.sencillo.data.packageChangesFlow
import io.github.leoglez10.sencillo.data.placeCall
import io.github.leoglez10.sencillo.data.prunePhotos
import io.github.leoglez10.sencillo.data.settingsFlow
import io.github.leoglez10.sencillo.data.updateSettings
import io.github.leoglez10.sencillo.ui.AdminAppsScreen
import io.github.leoglez10.sencillo.ui.AdminScreen
import io.github.leoglez10.sencillo.ui.AppsScreen
import io.github.leoglez10.sencillo.ui.CallScreen
import io.github.leoglez10.sencillo.ui.ConfirmScreen
import io.github.leoglez10.sencillo.ui.DialScreen
import io.github.leoglez10.sencillo.ui.EditFavoriteScreen
import io.github.leoglez10.sencillo.ui.EnterPinScreen
import io.github.leoglez10.sencillo.ui.HomeScreen
import io.github.leoglez10.sencillo.ui.LocalShownAt
import io.github.leoglez10.sencillo.ui.NewPinScreen
import io.github.leoglez10.sencillo.ui.RecoverScreen
import io.github.leoglez10.sencillo.ui.SencilloTheme
import io.github.leoglez10.sencillo.ui.SystemBarAppearance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Away longer than this, the phone comes back to the home screen and the settings lock again. */
private const val AWAY_MILLIS = 2 * 60_000L

sealed interface Place {
    data object Home : Place
    data object Call : Place
    data object Dial : Place
    data class Confirm(val target: Favorite) : Place
    data object Apps : Place
    data object EnterPin : Place
    data object NewPin : Place
    data object Recover : Place
    data object Admin : Place
    data object AdminApps : Place
    data class EditFavorite(val favorite: Favorite?) : Place
}

private fun Place.back(): Place = when (this) {
    Place.Dial, is Place.Confirm -> Place.Call
    Place.AdminApps, is Place.EditFavorite -> Place.Admin
    else -> Place.Home
}

class MainActivity : ComponentActivity() {

    private var place by mutableStateOf<Place>(Place.Home)
    private var leftAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Launcher(place) { place = it } }
    }

    override fun onStop() {
        super.onStop()
        leftAt = SystemClock.elapsedRealtime()
    }

    override fun onStart() {
        super.onStart()
        if (SystemClock.elapsedRealtime() - leftAt > AWAY_MILLIS) place = Place.Home
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        place = Place.Home
    }
}

@Composable
private fun Launcher(place: Place, go: (Place) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val stored by remember { context.settingsFlow() }.collectAsState(initial = null)
    val apps by produceState<List<AppInfo>?>(null) {
        suspend fun load() { value = loadApps(context).filter { it.packageName != context.packageName } }
        load()
        context.packageChangesFlow().collect { load() }
    }
    val settings = stored ?: return
    val chosenApps = remember(settings.apps, apps) { settings.apps ?: apps?.let { defaultApps(context, it) } ?: emptySet() }

    fun change(update: (Settings) -> Settings) {
        scope.launch {
            context.updateSettings(update)
            context.prunePhotos(context.settingsFlow().first().favorites)
        }
    }

    fun warnUnless(opened: Boolean) {
        if (!opened) Toast.makeText(context, R.string.call_failed, Toast.LENGTH_LONG).show()
    }

    fun call(target: Favorite) {
        warnUnless(placeCall(context, target.number))
        go(Place.Home)
    }

    fun askToCall(target: Favorite) = if (settings.confirmCalls) go(Place.Confirm(target)) else call(target)

    fun openSettings() = go(
        when {
            !settings.requirePin -> Place.Admin
            settings.pinHash.isEmpty() -> Place.NewPin
            else -> Place.EnterPin
        }
    )

    val home = { go(Place.Home) }
    BackHandler { go(place.back()) }

    SencilloTheme(settings) {
        val foreground = MaterialTheme.colorScheme.onBackground
        SystemBarAppearance(foreground, foreground)
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val shownAt = remember(place) { SystemClock.uptimeMillis() }
            CompositionLocalProvider(LocalShownAt provides shownAt) {
                when (place) {
                    Place.Home -> HomeScreen(
                        settings.moreOptions, { go(Place.Call) },
                        { if (settings.moreOptions) go(Place.Apps) else openSettings() }
                    )
                    Place.Call -> CallScreen(
                        settings.favorites, ::askToCall, { go(Place.Dial) }, { warnUnless(openRecentCalls(context)) }, home
                    )
                    Place.Dial -> DialScreen({ askToCall(Favorite("", it, it)) }, home)
                    is Place.Confirm -> ConfirmScreen(place.target, { call(place.target) }, home)
                    Place.Apps -> AppsScreen(
                        apps?.filter { it.key in chosenApps }, { launchApp(context, it.packageName, it.userSerial) }, ::openSettings, home
                    )
                    Place.EnterPin -> EnterPinScreen(settings.pinHash, { go(Place.Admin) }, { go(Place.Recover) }, home)
                    Place.NewPin -> NewPinScreen({ hash -> change { it.copy(pinHash = hash) }; go(Place.Admin) }, home)
                    Place.Recover -> RecoverScreen(home)
                    Place.Admin -> AdminScreen(
                        settings, ::change, { go(Place.EditFavorite(it)) }, { go(Place.AdminApps) }, { go(Place.NewPin) }, home
                    )
                    Place.AdminApps -> AdminAppsScreen(apps.orEmpty(), chosenApps, { key, on ->
                        change { old ->
                            val chosen = old.apps ?: chosenApps
                            old.copy(apps = if (on) chosen + key else chosen - key)
                        }
                    }, { go(Place.Admin) })
                    is Place.EditFavorite -> EditFavoriteScreen(place.favorite, { saved ->
                        change { old ->
                            val known = old.favorites.any { it.id == saved.id }
                            old.copy(
                                favorites = if (known) old.favorites.map { if (it.id == saved.id) saved else it } else old.favorites + saved
                            )
                        }
                        go(Place.Admin)
                    }, { go(Place.Admin) })
                }
            }
        }
    }
}
