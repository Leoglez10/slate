package io.github.leoglez10.sencillo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.leoglez10.sencillo.R
import io.github.leoglez10.sencillo.data.AppInfo

/** [apps] is null while they are still loading, so "no apps" never flashes. */
@Composable
fun AppsScreen(
    apps: List<AppInfo>?,
    onApp: (AppInfo) -> Unit,
    onSettings: () -> Unit,
    onHome: () -> Unit
) = Screen(stringResource(R.string.more_options)) {
    if (apps?.isEmpty() == true) {
        Message(stringResource(R.string.no_apps), Modifier.weight(1f))
    } else {
        PagedCards(apps.orEmpty(), stringResource(R.string.more_apps), Modifier.weight(1f)) { app, height ->
            CardRow(app.label, height, { onApp(app) }) {
                Image(rememberAppIcon(app, 72), null, Modifier.size(72.dp).clip(RoundedCornerShape(18.dp)))
            }
        }
    }
    BigButton(
        stringResource(R.string.family_settings), onSettings, Modifier.fillMaxWidth(),
        minHeight = 64.dp, color = Color.Transparent, onColor = MaterialTheme.colorScheme.onBackground
    )
    HomeButton(onHome)
}
