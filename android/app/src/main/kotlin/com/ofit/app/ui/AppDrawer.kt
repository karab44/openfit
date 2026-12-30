package com.ofit.app.ui
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusRequester
import androidx.compose.runtime.collectAsState
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.ArrowBack

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ofit.app.profile.Profile
import com.ofit.app.profile.ProfileAvatar
import com.ofit.app.ui.theme.OfitMenuColors
import com.ofit.app.ui.theme.OfitMenuSegments
import com.ofit.app.workout.AppScreen
import com.ofit.protocol.UnitSystem
import androidx.compose.ui.res.stringResource
import com.ofit.app.R

/**
 * The hamburger menu, in OpenFit's style: an accent-gradient header with who is running, grouped
 * places with tinted icons, and the small settings as segmented controls.
 */
@Composable
fun AppDrawerContent(
    current: AppScreen,
    profile: Profile,
    units: UnitSystem,
    fullscreen: Boolean,
    onGo: (AppScreen) -> Unit,
    onUnits: (UnitSystem) -> Unit,
    onFullscreen: (Boolean) -> Unit,
    /** Whether workouts set the belt's speed (issue #7). */
    autoSpeed: Boolean = true,
    onAutoSpeed: (Boolean) -> Unit = {},
    /** How large the app draws itself, in per cent (issue #9). */
    appSize: Int = AppSize.NORMAL,
    onAppSize: (Int) -> Unit = {},
    /** Whether the menu is open: a TV remote's focus moves into it, and back out when it shuts. */
    open: Boolean = false,
) {
    val accent = MaterialTheme.colorScheme.primary
    val firstItem = androidx.compose.runtime.remember { androidx.compose.ui.focus.FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var focusInside by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(open) {
        if (open) {
            // Only takes with a remote or keyboard: in touch mode nothing here is focusable.
            kotlinx.coroutines.delay(80)
            runCatching { firstItem.requestFocus() }
        } else if (focusInside) {
            focusManager.clearFocus()
        }
    }
    ModalDrawerSheet(
        modifier = Modifier.width(360.dp).onFocusChanged { focusInside = it.hasFocus },
        drawerContainerColor = Color(0xFF111116),
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
    ) {
        Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState())) {
            // Header: wordmark and who is running, over the profile's accent.
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, Color(0xFF111116))))
                    .padding(start = 24.dp, end = 20.dp, top = 28.dp, bottom = 20.dp),
            ) {
                Column {
                    Text(stringResource(R.string.app_name), color = accent, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.open_treadmill_control), color = OfitMenuColors.muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x1FFFFFFF))
                            .focusRequester(firstItem)
                            .clickable { onGo(AppScreen.Profiles) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfileAvatar(profile, 52.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(profile.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            Text(stringResource(R.string.drawer_theme_units, profile.accent.label, if (units == UnitSystem.METRIC) stringResource(R.string.kmh) else stringResource(R.string.mph)), color = OfitMenuColors.muted, fontSize = 12.sp)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = OfitMenuColors.muted)
                    }
                }
            }

            Section(stringResource(R.string.section_train))
            Item(stringResource(R.string.home), Icons.Filled.Home, current == AppScreen.Home) { onGo(AppScreen.Home) }
            Item(stringResource(R.string.quick_start), Icons.Filled.Bolt, current == AppScreen.QuickStart) { onGo(AppScreen.QuickStart) }
            Item(stringResource(R.string.workouts), Icons.AutoMirrored.Filled.List, current == AppScreen.Workouts || current == AppScreen.Rides || current is AppScreen.Ride || current == AppScreen.RideVideos || current == AppScreen.BikeSimulator) { onGo(AppScreen.Workouts) }
            Item(stringResource(R.string.series), Icons.Filled.VideoLibrary, current == AppScreen.Series) { onGo(AppScreen.Series) }
            Item(stringResource(R.string.virtual_routes), Icons.Filled.Terrain, current is AppScreen.Trails || current == AppScreen.RideTrails) { onGo(AppScreen.Trails()) }
            Item(stringResource(R.string.manual_control), Icons.Filled.Tune, current == AppScreen.ManualControl) { onGo(AppScreen.ManualControl) }

            Section(stringResource(R.string.section_discover))
            Item(stringResource(R.string.browse), Icons.Filled.Movie, current == AppScreen.Browse) { onGo(AppScreen.Browse) }
            Item(stringResource(R.string.find_a_video), Icons.Filled.Search, current == AppScreen.VideoSearch) { onGo(AppScreen.VideoSearch) }
            Item(stringResource(R.string.community_library), Icons.Filled.Groups, current == AppScreen.Library) { onGo(AppScreen.Library) }

            Section(stringResource(R.string.section_you))
            Item(stringResource(R.string.training_plans), Icons.Filled.CalendarMonth, current == AppScreen.Plans) { onGo(AppScreen.Plans) }
            Item(stringResource(R.string.history), Icons.Filled.History, current == AppScreen.History) { onGo(AppScreen.History) }
            Item(stringResource(R.string.devices), Icons.Filled.Bluetooth, current == AppScreen.HeartRate) { onGo(AppScreen.HeartRate) }
            Item(stringResource(R.string.profiles), Icons.Filled.People, current == AppScreen.Profiles) { onGo(AppScreen.Profiles) }
            Item(stringResource(R.string.coach_designer), Icons.AutoMirrored.Filled.DirectionsRun, current == AppScreen.CoachDesigner) { onGo(AppScreen.CoachDesigner) }

            Item(stringResource(R.string.keys_and_services), Icons.Filled.Key, current == AppScreen.AiKey) { onGo(AppScreen.AiKey) }
            Item(stringResource(R.string.language_title), Icons.Outlined.Language, current == AppScreen.Language) { onGo(AppScreen.Language) }
            Item(stringResource(R.string.about_and_legal), Icons.Filled.Info, current == AppScreen.Legal) { onGo(AppScreen.Legal) }

            Section(stringResource(R.string.section_settings))
            BackupItems()
            HealthConnectItem()
            // Units (km/h or mph) are part of each profile now: Profiles, then edit (user request, 2026-11-24).
            SettingSwitch(
                stringResource(R.string.automatic_speed),
                stringResource(if (autoSpeed) R.string.automatic_speed_on else R.string.automatic_speed_off),
                autoSpeed, onAutoSpeed,
            )
            SettingSwitch(stringResource(R.string.fullscreen), stringResource(R.string.fullscreen_description), fullscreen, onFullscreen)
            AppSizeSetting(appSize, onAppSize)
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SettingSwitch(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.padding(start = 24.dp, end = 20.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = OfitMenuColors.text, fontSize = 15.sp)
            Text(detail, color = OfitMenuColors.muted, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF111111),
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = OfitMenuColors.muted,
                uncheckedTrackColor = Color(0x22FFFFFF),
                uncheckedBorderColor = Color(0x33FFFFFF),
            ),
        )
    }
}

/** Smaller and larger, a step at a time; the whole app follows at once (issue #9). */
@Composable
private fun AppSizeSetting(percent: Int, onChange: (Int) -> Unit) {
    // The menu grows with the app, which pushed these buttons off the screen between two taps.
    val row = androidx.compose.runtime.remember { androidx.compose.foundation.relocation.BringIntoViewRequester() }
    val opened = androidx.compose.runtime.remember { percent }
    var changed by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(percent) {
        if (percent != opened) changed = true
        if (!changed) return@LaunchedEffect
        androidx.compose.runtime.withFrameNanos { }
        row.bringIntoView()
    }
    // At the end of the range a button dims but stays enabled: a disabled one drops a TV remote's focus.
    fun tint(usable: Boolean) = if (usable) OfitMenuColors.text else OfitMenuColors.muted.copy(alpha = 0.4f)
    // The focus and press highlight takes this colour; the menu's own is black, which did not show.
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.material3.LocalContentColor provides OfitMenuColors.text,
    ) {
    Row(
        Modifier.bringIntoViewRequester(row).padding(start = 24.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.app_size), color = OfitMenuColors.text, fontSize = 15.sp)
            Text(stringResource(R.string.app_size_description), color = OfitMenuColors.muted, fontSize = 12.sp)
        }
        androidx.compose.material3.IconButton(
            onClick = { onChange(AppSize.clean(percent - AppSize.STEP)) },
        ) { Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.app_size_smaller), tint = tint(percent > AppSize.SMALLEST)) }
        Text("$percent %", color = OfitMenuColors.text, fontSize = 15.sp)
        androidx.compose.material3.IconButton(
            onClick = { onChange(AppSize.clean(percent + AppSize.STEP)) },
        ) { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.app_size_larger), tint = tint(percent < AppSize.LARGEST)) }
    }
    }
}

/**
 * Backup (user request 2026-11-24): save everything to one file anywhere Android's picker reaches,
 * Google Drive included, and restore it on a new tablet. Android's own backup to Drive runs too.
 */
@Composable
private fun BackupItems() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var pendingRestore by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<android.net.Uri?>(null) }
    fun toast(text: String) = android.widget.Toast.makeText(context, text, android.widget.Toast.LENGTH_LONG).show()
    val save = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument(com.ofit.app.settings.BackupFiles.MIME),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val result = runCatching {
                context.contentResolver.openOutputStream(uri)!!.use { out ->
                    com.ofit.app.settings.BackupFiles.write(
                        com.ofit.app.settings.BackupFiles.prefsDir(context), context.filesDir, out,
                        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty(),
                    )
                }
            }
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                result.onSuccess { toast(context.getString(R.string.backup_saved, it)) }
                    .onFailure { toast(context.getString(R.string.backup_save_failed, it.message)) }
            }
        }
    }
    val open = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) pendingRestore = uri }

    Item(stringResource(R.string.save_a_backup), Icons.Filled.CloudUpload, false) { save.launch(com.ofit.app.settings.BackupFiles.suggestedName()) }
    Item(stringResource(R.string.restore_a_backup), Icons.Filled.CloudDownload, false) {
        if (com.ofit.app.settings.BackupFiles.workoutRunning(context)) toast(context.getString(R.string.finish_workout_first))
        else open.launch(arrayOf(com.ofit.app.settings.BackupFiles.MIME, "application/octet-stream"))
    }
    pendingRestore?.let { uri ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text(stringResource(R.string.restore_this_backup)) },
            text = {
                Text(
                    stringResource(R.string.restore_backup_body),
                )
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    pendingRestore = null
                    scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        val result = runCatching {
                            context.contentResolver.openInputStream(uri)!!.use {
                                com.ofit.app.settings.BackupFiles.restore(it, com.ofit.app.settings.BackupFiles.prefsDir(context), context.filesDir)
                            }
                        }
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            result.onSuccess {
                                toast(context.getString(R.string.restored_files, it))
                                com.ofit.app.settings.BackupFiles.restartApp(context)
                            }.onFailure { toast(context.getString(R.string.nothing_was_changed, it.message)) }
                        }
                    }
                }) { Text(stringResource(R.string.restore)) }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { pendingRestore = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title.uppercase(),
        color = OfitMenuColors.muted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.4.sp,
        modifier = Modifier.padding(start = 26.dp, top = 18.dp, bottom = 6.dp),
    )
}

@Composable
private fun Item(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(if (selected) accent else accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) Color(0xFF111111) else accent, modifier = Modifier.size(20.dp))
        }
        Text(
            label,
            color = if (selected) accent else OfitMenuColors.text,
            fontSize = 16.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}


/** Opens the menu; null on screens where it is not offered (the workout, "Who's running?"). */
val LocalOpenMenu = androidx.compose.runtime.staticCompositionLocalOf<(() -> Unit)?> { null }

/** Back, the same on every screen: a round button with an arrow (after Nuvio's back button). */
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Box(
        modifier
            .size(48.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClickLabel = stringResource(R.string.back), onClick = onClick),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        Icon(
            androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back),
            modifier = Modifier.size(24.dp),
        )
    }
}

/** The ☰ button for a screen's header; draws nothing where the menu is not offered. */
@Composable
fun MenuButton() {
    val open = LocalOpenMenu.current ?: return
    androidx.compose.material3.IconButton(onClick = open, modifier = Modifier.size(56.dp)) {
        Icon(androidx.compose.material.icons.Icons.Filled.Menu, contentDescription = stringResource(R.string.menu), modifier = Modifier.size(30.dp))
    }
}


/** Health Connect (P17): turn on writing finished workouts there, grant access, send past ones. */
@androidx.compose.runtime.Composable
private fun HealthConnectItem() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val health = (context.applicationContext as com.ofit.app.TreadmillApplication).controller.health
    val history = (context.applicationContext as com.ofit.app.TreadmillApplication).controller.history
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var open by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val enabled by health.enabled.collectAsState()
    val status by health.status.collectAsState()
    var granted by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(open) { if (open) granted = runCatching { health.hasPermissions() }.getOrDefault(false) }
    val ask = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.health.connect.client.PermissionController.createRequestPermissionResultContract(),
    ) { got ->
        granted = got.containsAll(health.permissions)
        health.setEnabled(granted)
    }
    Item(stringResource(R.string.health_connect), Icons.Filled.FavoriteBorder, false) { open = true }
    if (open) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(stringResource(R.string.health_connect)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!health.available) {
                        Text(stringResource(R.string.health_connect_unavailable))
                    } else {
                        Text(stringResource(R.string.health_connect_description))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.send_workouts), Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                            androidx.compose.material3.Switch(checked = enabled && granted, onCheckedChange = { on ->
                                if (on && !granted) ask.launch(health.permissions) else health.setEnabled(on)
                            })
                        }
                        if (enabled && granted) {
                            androidx.compose.material3.OutlinedButton(onClick = {
                                scope.launch { health.send(history.entries.value) }
                            }) { Text(stringResource(R.string.send_all_past_workouts)) }
                        }
                        status?.let { Text(it, color = Color(0xB3FFFFFF)) }
                    }
                }
            },
            confirmButton = { androidx.compose.material3.TextButton(onClick = { open = false }) { Text(stringResource(R.string.done)) } },
        )
    }
}
