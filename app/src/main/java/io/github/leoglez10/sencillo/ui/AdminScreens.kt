package io.github.leoglez10.sencillo.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract.CommonDataKinds.Phone
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.leoglez10.sencillo.R
import io.github.leoglez10.sencillo.data.AppInfo
import io.github.leoglez10.sencillo.data.Favorite
import io.github.leoglez10.sencillo.data.Look
import io.github.leoglez10.sencillo.data.Settings
import io.github.leoglez10.sencillo.data.TextSize
import io.github.leoglez10.sencillo.data.canCallDirectly
import io.github.leoglez10.sencillo.data.homeSettingsIntent
import io.github.leoglez10.sencillo.data.isCallable
import io.github.leoglez10.sencillo.data.isDefaultLauncher
import io.github.leoglez10.sencillo.data.requestDefaultLauncherIntent
import io.github.leoglez10.sencillo.data.restored
import io.github.leoglez10.sencillo.data.savePhoto
import io.github.leoglez10.sencillo.data.tryStart
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun AdminScreen(
    settings: Settings,
    onChange: ((Settings) -> Settings) -> Unit,
    onEdit: (Favorite?) -> Unit,
    onApps: () -> Unit,
    onNewPin: () -> Unit,
    onHome: () -> Unit
) = Screen(stringResource(R.string.family_settings)) {
    val context = LocalContext.current
    var removing by remember { mutableStateOf<Favorite?>(null) }
    var restoring by remember { mutableStateOf(false) }

    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SetupSection()

        Section(R.string.favorites)
        settings.favorites.forEach { favorite ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(favorite.name, favorite.photo, 48.dp)
                Column(Modifier.weight(1f)) {
                    Text(favorite.name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text(favorite.number, fontSize = 18.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val edit = stringResource(R.string.edit_name, favorite.name)
                val remove = stringResource(R.string.remove_name, favorite.name)
                AdminButton(R.string.edit, Modifier.weight(1f).semantics { contentDescription = edit }) { onEdit(favorite) }
                AdminButton(R.string.remove, Modifier.weight(1f).semantics { contentDescription = remove }) { removing = favorite }
            }
        }
        AdminButton(R.string.add_favorite) { onEdit(null) }

        Section(R.string.more_options_section)
        Toggle(R.string.show_more_options, settings.moreOptions) { on -> onChange { it.copy(moreOptions = on) } }
        AdminButton(R.string.choose_apps, onClick = onApps)

        Section(R.string.text_size)
        Choice(R.string.text_normal, settings.textSize == TextSize.NORMAL) { onChange { it.copy(textSize = TextSize.NORMAL) } }
        Choice(R.string.text_large, settings.textSize == TextSize.LARGE) { onChange { it.copy(textSize = TextSize.LARGE) } }
        Choice(R.string.text_huge, settings.textSize == TextSize.HUGE) { onChange { it.copy(textSize = TextSize.HUGE) } }

        Section(R.string.colors)
        Choice(R.string.look_light, settings.look == Look.LIGHT) { onChange { it.copy(look = Look.LIGHT) } }
        Choice(R.string.look_dark, settings.look == Look.DARK) { onChange { it.copy(look = Look.DARK) } }
        Choice(R.string.look_contrast, settings.look == Look.CONTRAST) { onChange { it.copy(look = Look.CONTRAST) } }

        Section(R.string.usage)
        Toggle(R.string.confirm_calls, settings.confirmCalls) { on -> onChange { it.copy(confirmCalls = on) } }
        Toggle(R.string.haptics, settings.haptics) { on -> onChange { it.copy(haptics = on) } }
        Toggle(R.string.require_pin, settings.requirePin) { on -> onChange { it.copy(requirePin = on) } }
        AdminButton(R.string.change_pin, onClick = onNewPin)

        Section(R.string.phone)
        AdminButton(R.string.android_settings) { context.tryStart(Intent(android.provider.Settings.ACTION_SETTINGS)) }
        AdminButton(R.string.change_home) { homeSettingsIntent(context)?.let(context::tryStart) }
        AdminButton(R.string.restore) { restoring = true }
    }
    HomeButton(onHome)

    removing?.let { favorite ->
        Ask(stringResource(R.string.remove_question, favorite.name), R.string.remove, { removing = null }) {
            onChange { old -> old.copy(favorites = old.favorites.filter { it.id != favorite.id }) }
        }
    }
    if (restoring) {
        Ask(stringResource(R.string.restore_question), R.string.restore_yes, { restoring = false }) { onChange { it.restored() } }
    }
}

/** What is still missing for the launcher to work. It disappears once everything is granted. */
@Composable
private fun SetupSection() {
    val context = LocalContext.current
    var isHome by remember { mutableStateOf(isDefaultLauncher(context)) }
    var canCall by remember { mutableStateOf(canCallDirectly(context)) }
    LifecycleResumeEffect(Unit) {
        isHome = isDefaultLauncher(context)
        canCall = canCallDirectly(context)
        onPauseOrDispose { }
    }
    val homeRole = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        isHome = isDefaultLauncher(context)
    }
    val callPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canCall = granted
        // After two refusals Android stops asking, and only its settings can grant the permission.
        val blocked = !granted && !ActivityCompat.shouldShowRequestPermissionRationale(context as Activity, Manifest.permission.CALL_PHONE)
        if (blocked) {
            context.tryStart(
                Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
            )
        }
    }
    if (isHome && canCall) return
    Section(R.string.setup)
    if (!isHome) AdminButton(R.string.setup_home) { requestDefaultLauncherIntent(context)?.let(homeRole::launch) }
    if (!canCall) {
        AdminButton(R.string.setup_calls) { callPermission.launch(Manifest.permission.CALL_PHONE) }
        Text(stringResource(R.string.setup_calls_hint), fontSize = 18.sp)
    }
}

@Composable
fun AdminAppsScreen(apps: List<AppInfo>, chosen: Set<String>, onChange: (String, Boolean) -> Unit, onDone: () -> Unit) =
    Screen(stringResource(R.string.choose_apps)) {
        // Sorted once, so a row does not jump away from the finger that just switched it.
        val sorted = remember(apps) { apps.sortedByDescending { it.key in chosen } }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(sorted, key = { it.key }) { app ->
                ToggleRow(app.label, app.key in chosen, { on -> onChange(app.key, on) }) {
                    Image(rememberAppIcon(app, 40), null, Modifier.size(40.dp))
                }
            }
        }
        BigButton(stringResource(R.string.back_settings), onDone, Modifier.fillMaxWidth())
    }

@Composable
fun EditFavoriteScreen(favorite: Favorite?, onSave: (Favorite) -> Unit, onDone: () -> Unit) =
    Screen(stringResource(if (favorite == null) R.string.new_favorite else R.string.edit_favorite)) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var draft by remember { mutableStateOf(favorite ?: Favorite(UUID.randomUUID().toString(), "", "")) }
        var photoFailed by remember { mutableStateOf(false) }
        var copying by remember { mutableStateOf(false) }

        val pickContact = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            result.data?.data?.let(context::readPickedContact)?.let { (name, number) -> draft = draft.copy(name = name, number = number) }
        }
        val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) scope.launch {
                copying = true
                val photo = context.savePhoto(uri)
                copying = false
                photoFailed = photo == null
                if (photo != null) draft = draft.copy(photo = photo)
            }
        }

        Column(
            Modifier.weight(1f).imePadding().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AdminButton(R.string.pick_contact) {
                runCatching { pickContact.launch(Intent(Intent.ACTION_PICK).setType(Phone.CONTENT_TYPE)) }
            }
            Avatar(draft.name, draft.photo, 120.dp)
            AdminButton(R.string.pick_photo) {
                pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            if (photoFailed) Text(stringResource(R.string.photo_failed), color = MaterialTheme.colorScheme.error, fontSize = 18.sp)
            if (draft.photo.isNotBlank()) AdminButton(R.string.remove_photo) { draft = draft.copy(photo = "") }
            OutlinedTextField(
                draft.name, { draft = draft.copy(name = it) }, Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.name)) }, singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            val invalid = draft.number.isNotBlank() && !isCallable(draft.number)
            OutlinedTextField(
                draft.number, { draft = draft.copy(number = it) }, Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.number)) }, singleLine = true, isError = invalid,
                supportingText = if (invalid) ({ Text(stringResource(R.string.number_invalid)) }) else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            if (!copying && draft.name.isNotBlank() && isCallable(draft.number)) {
                BigButton(
                    stringResource(R.string.save), { onSave(draft.copy(name = draft.name.trim(), number = draft.number.trim())) },
                    Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary,
                    onColor = MaterialTheme.colorScheme.onPrimary, line = MaterialTheme.colorScheme.primary
                )
            }
        }
        BigButton(stringResource(R.string.back_settings), onDone, Modifier.fillMaxWidth())
    }

/** The picker grants access to the one number that was chosen, so the contacts permission is not needed. */
private fun Context.readPickedContact(uri: Uri): Pair<String, String>? = runCatching {
    contentResolver.query(uri, arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER), null, null, null)?.use {
        if (it.moveToFirst()) it.getString(0).orEmpty() to it.getString(1).orEmpty() else null
    }
}.getOrNull()

@Composable
private fun Section(title: Int) {
    Text(
        stringResource(title), Modifier.padding(top = 14.dp).semantics { heading() },
        fontSize = 22.sp, fontWeight = FontWeight.Bold
    )
}

@Composable
private fun AdminButton(text: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    BigButton(stringResource(text), onClick, modifier.fillMaxWidth(), minHeight = 56.dp, fontSize = 18.sp)
}

@Composable
private fun Toggle(text: Int, checked: Boolean, onChange: (Boolean) -> Unit) = ToggleRow(stringResource(text), checked, onChange) { }

@Composable
private fun ToggleRow(text: String, checked: Boolean, onChange: (Boolean) -> Unit, picture: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(checked, role = Role.Switch, onValueChange = onChange),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        picture()
        Text(text, Modifier.weight(1f), fontSize = 18.sp)
        Switch(checked, null)
    }
}

@Composable
private fun Choice(text: Int, selected: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(selected, role = Role.RadioButton, onClick = onSelect),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected, null)
        Text(stringResource(text), fontSize = 18.sp)
    }
}

@Composable
private fun Ask(question: String, yes: Int, onClose: () -> Unit, onYes: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        text = { Text(question, fontSize = 20.sp) },
        confirmButton = { TextButton({ onClose(); onYes() }) { Text(stringResource(yes), fontSize = 20.sp) } },
        dismissButton = { TextButton(onClose) { Text(stringResource(R.string.cancel), fontSize = 20.sp) } }
    )
}
