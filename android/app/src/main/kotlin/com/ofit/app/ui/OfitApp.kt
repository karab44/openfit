package com.ofit.app.ui

import com.ofit.app.ui.theme.LocalSeekFocused
import com.ofit.app.ui.theme.LocalSliderFocused
import com.ofit.app.ui.theme.LocalTextFieldFocused
import com.ofit.app.ui.theme.focusScrollReporter
import com.ofit.app.ui.theme.remoteSlider
import com.ofit.app.ui.theme.remoteTextField
import androidx.compose.material3.Icon

import androidx.compose.material.icons.automirrored.filled.DirectionsRun

import androidx.compose.ui.unit.sp

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected

import androidx.compose.material.icons.filled.Menu
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import com.ofit.app.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ofit.app.CrashLog
import com.ofit.app.TreadmillController
import com.ofit.app.library.LibraryScreen
import com.ofit.app.library.VideoSearchScreen
import com.ofit.app.settings.LocalUnits
import com.ofit.protocol.UnitSystem
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.CompositionLocalProvider
import com.ofit.app.workout.AppScreen
import com.ofit.app.workout.WorkoutEditorScreen
import com.ofit.app.workout.VisualEditorScreen
import com.ofit.app.workout.WorkoutListScreen
import com.ofit.app.workout.WorkoutRunScreen
import com.ofit.protocol.ConnectionState
import com.ofit.protocol.MachineReadiness
import com.ofit.protocol.SafetyLimits
import com.ofit.protocol.TreadmillState
import com.ofit.protocol.WorkoutMode
import com.ofit.transport.Scanner

/**
 * The whole application.
 *
 * The app is deliberately small, so a plain screen model is clearer than a navigation graph.
 * The controller is the single source of truth: it owns the connection, the workout programs, and
 * the running program.
 */
@Composable
fun OfitApp(
    controller: TreadmillController,
    screen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    onScan: () -> Unit,
) {
    val state by controller.state.collectAsStateWithLifecycle()
    val message by controller.message.collectAsStateWithLifecycle()
    val devices by controller.devices.collectAsStateWithLifecycle()
    val scanning by controller.scanning.collectAsStateWithLifecycle()
    val limits by controller.limits.collectAsStateWithLifecycle()
    val workouts by controller.workouts.workouts.collectAsStateWithLifecycle()
    val engine by controller.workouts.snapshot.collectAsStateWithLifecycle()
    val preview by controller.workouts.preview.collectAsStateWithLifecycle()
    val units by controller.settings.units.collectAsStateWithLifecycle()
    val videoResults by controller.library.results.collectAsStateWithLifecycle()
    val videoSearching by controller.library.searching.collectAsStateWithLifecycle()
    val videoSearchError by controller.library.searchError.collectAsStateWithLifecycle()
    val analysis by controller.library.analysis.collectAsStateWithLifecycle()
    val libraryEntries by controller.library.entries.collectAsStateWithLifecycle()
    val libraryLoading by controller.library.loading.collectAsStateWithLifecycle()
    val libraryError by controller.library.libraryError.collectAsStateWithLifecycle()
    val heartRate by controller.heart.shown.collectAsStateWithLifecycle()
    val heartSummaryOnly by controller.heart.summary.collectAsStateWithLifecycle()
    val estimatedCalories by controller.heart.calories.collectAsStateWithLifecycle()
    val playbackRate by controller.workouts.effectiveRate.collectAsStateWithLifecycle()
    val chosenRate by controller.workouts.playbackRate.collectAsStateWithLifecycle()
    val matchSpeed by controller.workouts.matchSpeed.collectAsStateWithLifecycle()
    val autoSpeed by controller.settings.autoSpeed.collectAsStateWithLifecycle()
    val heartSummary = heartSummaryOnly.copy(calories = estimatedCalories)
    val hudTiles by controller.settings.hudTiles.collectAsStateWithLifecycle()
    val hudSwapped by controller.settings.hudSwapped.collectAsStateWithLifecycle()
    val historyEntries by controller.history.entries.collectAsStateWithLifecycle()
    val coachStatus by controller.coach.status.collectAsStateWithLifecycle()
    val coachNotice by controller.coach.notice.collectAsStateWithLifecycle()
    val coachLevel by controller.heart.coachLevel.collectAsStateWithLifecycle()
    val hasGeminiKey by controller.secrets.hasGeminiKey.collectAsStateWithLifecycle()
    val startProblem by controller.workouts.startProblem.collectAsStateWithLifecycle()
    val profileList by controller.profiles.profiles.collectAsStateWithLifecycle()
    val currentProfile by controller.profiles.current.collectAsStateWithLifecycle()
    val heartAge by controller.heart.age.collectAsStateWithLifecycle()
    val heartMaxHr by controller.heart.maxHr.collectAsStateWithLifecycle()
    val heartWeight by controller.heart.weightKg.collectAsStateWithLifecycle()
    val heartFtp by controller.heart.ftpWatts.collectAsStateWithLifecycle()
    val heartSex by controller.heart.sex.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var crash by remember { mutableStateOf(CrashLog.read(context)) }
    // A topic chosen on Browse, so the search screen opens with it filled in.
    var videoTopic by remember { mutableStateOf("") }
    // Where the Gemini key screen was opened from, so Back returns there.
    var aiKeyFrom by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    // Where the video search was opened from, so Back returns there (Browse, Home or My workouts).
    var searchFrom by remember { mutableStateOf<AppScreen>(AppScreen.Workouts) }
    fun openSearch() {
        if (screen != AppScreen.VideoSearch) searchFrom = screen
        onNavigate(AppScreen.VideoSearch)
    }

    // "Quit workout?": asked before a running workout is ended, from End, Back or the screen's back.
    var askQuit by remember { mutableStateOf(false) }

    // An update was found (user request 2026-11-25): asked on Home only, never during a workout,
    // and only installed on the runner's yes (Android then asks too).
    val updateState by controller.updater.state.collectAsStateWithLifecycle()
    val offered = (updateState as? com.ofit.app.settings.AppUpdater.State.Available)?.release
    var updateAnswered by remember { mutableStateOf<String?>(null) }
    if (offered != null && screen == AppScreen.Home && !engine.isActive && !engine.isFinished &&
        updateAnswered != offered.version && controller.updater.wantsAsking(offered) && !controller.updater.isDevelopmentBuild
    ) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { updateAnswered = offered.version },
            title = { Text(stringResource(R.string.misc_version_available, offered.version)) },
            text = { Text(stringResource(R.string.misc_update_body)) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    updateAnswered = offered.version
                    controller.updater.install(offered)
                }) { Text(stringResource(R.string.update)) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = {
                    updateAnswered = offered.version
                    controller.updater.laterFor(offered.version)
                }) { Text(stringResource(R.string.later)) }
            },
        )
    }

    // System Back goes up one level instead of closing the app. While a workout is running it does
    // nothing: leaving the screen would hide the controls of a moving belt, so the workout has to
    // be ended (or paused) on screen first.
    BackHandler(enabled = screen != AppScreen.Home) {
        when (screen) {
            AppScreen.Home -> Unit
            AppScreen.Workouts -> onNavigate(AppScreen.Home)
            AppScreen.HeartRate -> {
                controller.heart.stopScan()
                onNavigate(AppScreen.Home)
            }
            AppScreen.History -> onNavigate(AppScreen.Home)
            AppScreen.ManualControl -> onNavigate(AppScreen.Home)
            AppScreen.Legal -> onNavigate(AppScreen.Home)
            AppScreen.QuickStart -> onNavigate(AppScreen.Home)
            is AppScreen.Trails -> onNavigate(AppScreen.Home)
            AppScreen.BikeSimulator -> onNavigate(AppScreen.Workouts)
            AppScreen.Rides -> onNavigate(AppScreen.Home)
            is AppScreen.Ride -> onNavigate(if (screen.land != null) AppScreen.RideTrails else AppScreen.Workouts)
            AppScreen.RideTrails -> onNavigate(AppScreen.Workouts)
            AppScreen.RideVideos -> onNavigate(AppScreen.Workouts)
            AppScreen.AiKey -> onNavigate(AppScreen.Home)
            AppScreen.Language -> onNavigate(AppScreen.Home)
            AppScreen.Profiles -> onNavigate(AppScreen.Home)
            AppScreen.Browse -> onNavigate(AppScreen.Home)
            AppScreen.CoachDesigner -> onNavigate(AppScreen.Home)
            AppScreen.Plans -> onNavigate(AppScreen.Home)
            AppScreen.Series -> onNavigate(AppScreen.Home)
            AppScreen.VideoSearch -> {
                controller.library.clearAnalysis()
                onNavigate(searchFrom)
            }
            is AppScreen.Run -> if (engine.isActive) askQuit = true else onNavigate(AppScreen.Workouts)
            is AppScreen.Summary -> onNavigate(AppScreen.Home)
            else -> onNavigate(AppScreen.Workouts)
        }
    }

    // Re-read the saved workouts each time the list is shown, so a file added or changed outside
    // the app (or by another screen) appears without a restart.
    androidx.compose.runtime.LaunchedEffect(screen) {
        if (screen == AppScreen.Workouts) controller.workouts.refresh()
    }

    // The safety and legal notice comes before anything else, until accepted.
    val legalAccepted by controller.settings.legalAccepted.collectAsStateWithLifecycle()
    if (!legalAccepted) {
        DisclaimerGate(onAccept = controller.settings::acceptLegal)
        return
    }

    CompositionLocalProvider(LocalUnits provides units) {
    // OpenFit was closed during a workout and the belt is still going: offer to stop it.
    val leftRunning by controller.leftRunning.collectAsStateWithLifecycle()
    if (leftRunning && state.connectionState == com.ofit.protocol.ConnectionState.CONNECTED && controller.beltMoving(state)) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.treadmill_still_running)) },
            text = {
                Text(stringResource(R.string.belt_kept_running, units.speedText(state.displayedSpeedKph ?: 0.0)))
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = { controller.stopLeftRunning() },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFFDC2626)),
                ) { Text(stringResource(R.string.stop_the_belt)) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { controller.clearLeftRunning() }) { Text(stringResource(R.string.leave_it_running)) }
            },
        )
    }
    // The menu opens from every screen except the workout itself and "Who's running?".
    val drawerState = androidx.compose.material3.rememberDrawerState(androidx.compose.material3.DrawerValue.Closed)
    val drawerScope = androidx.compose.runtime.rememberCoroutineScope()
    val fullscreenSetting by controller.settings.fullscreen.collectAsStateWithLifecycle()
    val appSize by controller.settings.appSize.collectAsStateWithLifecycle()
    // The menu is on every screen (user request). From a running workout, leaving asks first.
    val menuAllowed = true
    val openMenu: (() -> Unit)? = if (menuAllowed) ({ drawerScope.launch { drawerState.open() } }) else null
    // The screen's own focus: where focus goes when the menu shuts, and when a screen opens with
    // nothing focused. Declared here so the drawer can hand it back on Right.
    val screenFocus = remember { FocusRequester() }
    // Back closes the open menu; on Home it left the app instead (a TV remote's Back, issue #4).
    BackHandler(enabled = drawerState.targetValue == androidx.compose.material3.DrawerValue.Open) {
        drawerScope.launch { drawerState.close() }
    }
    // A menu left open while going to the workout screen (which has no menu) drew nothing but still
    // caught every tap, so Start, the menu and Hide did nothing. Shut it whenever the screen changes.
    androidx.compose.runtime.LaunchedEffect(screen) {
        if (drawerState.currentValue != androidx.compose.material3.DrawerValue.Closed) {
            drawerState.snapTo(androidx.compose.material3.DrawerValue.Closed)
        }
    }
    androidx.compose.material3.ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = screen !is AppScreen.Run && screen !is AppScreen.Ride, // no edge swipe over the workout controls
        drawerContent = {
            if (menuAllowed) {
                AppDrawerContent(
                    current = screen,
                    profile = currentProfile,
                    units = units,
                    fullscreen = fullscreenSetting,
                    autoSpeed = autoSpeed,
                    onAutoSpeed = controller.workouts::setAutoSpeed,
                    onGo = { destination ->
                        drawerScope.launch { drawerState.close() }
                        when {
                            screen is AppScreen.Run && engine.isActive && destination != screen -> askQuit = true
                            destination == screen -> Unit
                            destination == AppScreen.VideoSearch -> {
                                videoTopic = ""
                                openSearch()
                            }
                            else -> {
                                if (destination == AppScreen.Workouts) controller.workouts.refresh()
                                onNavigate(destination)
                            }
                        }
                    },
                    onUnits = controller.settings::setUnits,
                    onFullscreen = controller.settings::setFullscreen,
                    appSize = appSize,
                    onAppSize = controller.settings::setAppSize,
                    open = drawerState.targetValue == androidx.compose.material3.DrawerValue.Open,
                    onClose = { drawerScope.launch { drawerState.close() } },
                    screenFocus = screenFocus,
                )
            }
        },
    ) {
    CompositionLocalProvider(
        LocalOpenMenu provides openMenu,
        LocalTextFieldFocused provides remember { mutableStateOf(false) },
        LocalSliderFocused provides remember { mutableStateOf(false) },
        LocalSeekFocused provides remember { mutableStateOf(false) },
    ) {
    // A TV remote needs somewhere to start (issue #4). When the screen changes, the button that had
    // focus goes with it, and from nothing focused Up and Down did nothing (only Left and Right found
    // the new screen), so the remote looked dead. With the remote in use (never with touch), a screen
    // that opens with nothing focused hands focus to its own first control: on the workout screen that
    // is the menu button, never Start. Asked of the screen, not the window, so it cannot land in the
    // closed menu, whose items stay composed off to the side.
    val inputModes = androidx.compose.ui.platform.LocalInputModeManager.current
    var screenHasFocus by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(screen) {
        if (inputModes.inputMode != androidx.compose.ui.input.InputMode.Keyboard) return@LaunchedEffect
        // Let the new screen compose and lay out first.
        repeat(2) { androidx.compose.runtime.withFrameNanos { } }
        if (!screenHasFocus) screenFocus.requestFocus()
    }
    // Captured here, during composition: a key handler cannot read a CompositionLocal itself.
    val focusManager = LocalFocusManager.current
    val textFieldFocused = LocalTextFieldFocused.current
    val sliderFocused = LocalSliderFocused.current
    val seekFocused = LocalSeekFocused.current
    Surface(
        modifier = Modifier.fillMaxSize()
            .onFocusChanged { screenHasFocus = it.hasFocus }
            .focusRequester(screenFocus)
            .focusGroup()
            .onPreviewKeyEvent { e ->
                // Left off the left edge of a screen opens the hamburger menu, instead of losing
                // the selection. Only when nothing is to the left at all, and never while a text
                // field, slider or seek bar has the arrows for itself. The drawer has its own
                // focus, so this never fires while it is open.
                if (e.key != Key.DirectionLeft || drawerState.targetValue == androidx.compose.material3.DrawerValue.Open ||
                    textFieldFocused.value || sliderFocused.value || seekFocused.value
                ) return@onPreviewKeyEvent false
                if (e.type == KeyEventType.KeyDown && !focusManager.moveFocus(FocusDirection.Left)) {
                    openMenu?.invoke()
                }
                true
            },
    ) {
        when (screen) {
            AppScreen.Home -> HomeScreen(
                state = state,
                message = message,
                devices = devices,
                scanning = scanning,
                limits = limits,
                controller = controller,
                crash = crash,
                onDismissCrash = {
                    crash = null
                    CrashLog.clear(context)
                },
                onScan = onScan,
                onOpenWorkouts = { onNavigate(AppScreen.Workouts) },
                units = units,
                onUnits = controller.settings::setUnits,
                onHeartRate = { onNavigate(AppScreen.HeartRate) },
                onHistory = { onNavigate(AppScreen.History) },
                profile = currentProfile,
                onProfiles = { onNavigate(AppScreen.Profiles) },
                onBrowse = { onNavigate(AppScreen.Browse) },
                onNavigate = { destination ->
                    if (destination == AppScreen.Workouts) controller.workouts.refresh()
                    if (destination == AppScreen.VideoSearch) {
                        videoTopic = ""
                        openSearch()
                    } else {
                        onNavigate(destination)
                    }
                },
            )

            AppScreen.CoachDesigner -> com.ofit.app.workout.CoachDesignerScreen(onBack = { onNavigate(AppScreen.Home) })

            AppScreen.AiKey -> com.ofit.app.settings.AiKeyScreen(
                secrets = controller.secrets,
                onBack = {
                    onNavigate(aiKeyFrom)
                    aiKeyFrom = AppScreen.Home
                },
            )

            AppScreen.Language -> com.ofit.app.settings.LanguageScreen(
                settings = controller.settings,
                onBack = { onNavigate(AppScreen.Home) },
            )

            AppScreen.Plans -> com.ofit.app.workout.PlansScreen(
                profileKey = controller.profiles.fileName("plan", "json"),
                history = controller.history.entries.collectAsState().value,
                onStart = { program ->
                    controller.workouts.clearFinished()
                    onNavigate(AppScreen.Run(planOneOff(program, limits)))
                },
                onBack = { onNavigate(AppScreen.Home) },
            )

            AppScreen.Series -> com.ofit.app.workout.SeriesScreen(
                history = controller.history.entries.collectAsState().value,
                saved = workouts,
                onStart = { workout ->
                    controller.workouts.clearFinished()
                    startSeriesWorkout(context, drawerScope, workout, limits, onNavigate)
                },
                onBack = { onNavigate(AppScreen.Home) },
            )

            AppScreen.QuickStart -> com.ofit.app.workout.QuickStartScreen(
                limits = limits,
                body = controller.heart.body,
                onGo = { program ->
                    // Not saved to My workouts: a one-off. History still records it when run.
                    val oneOff = com.ofit.app.data.SavedWorkout(
                        id = "quick-start",
                        program = program,
                        updatedAtMillis = System.currentTimeMillis(),
                    )
                    controller.workouts.clearFinished()
                    onNavigate(AppScreen.Run(oneOff))
                },
                onBack = { onNavigate(AppScreen.Home) },
            )

            AppScreen.Rides -> com.ofit.app.workout.RidesScreen(
                ftpWatts = heartFtp,
                onPick = { program -> onNavigate(AppScreen.Ride(program)) },
                onVirtual = { onNavigate(AppScreen.RideTrails) },
                onVideos = { onNavigate(AppScreen.RideVideos) },
                onRun = { onNavigate(AppScreen.Workouts) },
                onSimulator = { onNavigate(AppScreen.BikeSimulator) },
                onBack = { onNavigate(AppScreen.Home) },
            )

            is AppScreen.Ride -> FitWorkoutScreen { com.ofit.app.workout.RideScreen(
                program = screen.program,
                ftpWatts = heartFtp,
                weightKg = heartWeight,
                heartRate = heartRate,
                liveBike = controller.bike.collectAsState().value,
                onSaveFtp = { controller.heart.setFtpWatts(it) },
                land = screen.land,
                onBack = { onNavigate(if (screen.youtubeId != null) AppScreen.RideVideos else if (screen.land != null) AppScreen.RideTrails else AppScreen.Workouts) },
                youtubeId = screen.youtubeId,
            ) }

            AppScreen.RideVideos -> com.ofit.app.workout.RideVideosScreen(
                ftpWatts = heartFtp,
                onGo = { video, program -> onNavigate(AppScreen.Ride(program, youtubeId = video)) },
                onBack = { onNavigate(AppScreen.Workouts) },
            )

            AppScreen.RideTrails -> com.ofit.app.workout.RideTrailsScreen(
                ftpWatts = heartFtp,
                onRun = { onNavigate(AppScreen.Trails()) },
                onGo = { trail, program -> onNavigate(AppScreen.Ride(program, land = trail.key)) },
                onBack = { onNavigate(AppScreen.Workouts) },
            )

            AppScreen.BikeSimulator -> com.ofit.app.workout.BikeSimulatorScreen(
                ftpWatts = heartFtp,
                weightKg = heartWeight,
                onBack = { onNavigate(AppScreen.Workouts) },
            )

            is AppScreen.Trails -> com.ofit.app.workout.TrailsScreen(
                initialKey = screen.key,
                onRide = { onNavigate(AppScreen.RideTrails) },
                limits = limits,
                onGo = { trail, program ->
                    // A one-off like Quick start; History still records it when run.
                    val oneOff = com.ofit.app.data.SavedWorkout(
                        id = "trail-" + trail.key,
                        program = program.fitTo(limits),
                        updatedAtMillis = System.currentTimeMillis(),
                    )
                    controller.workouts.clearFinished()
                    onNavigate(AppScreen.Run(oneOff, land = trail.key))
                },
                onBack = { onNavigate(AppScreen.Home) },
            )

            AppScreen.Legal -> LegalScreen(
                versionName = runCatching {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName
                }.getOrNull() ?: "",
                buildTime = com.ofit.app.BuildConfig.BUILD_TIME,
                updater = controller.updater,
                onBack = { onNavigate(AppScreen.Home) },
            )

            AppScreen.Profiles -> com.ofit.app.profile.ProfileSelectionScreen(
                profiles = profileList,
                current = currentProfile,
                onSelect = { profile ->
                    controller.profiles.select(profile)
                    onNavigate(AppScreen.Home)
                },
                onAdd = { name, color, accent, icon -> controller.profiles.add(name, color, accent, icon) },
                onUpdate = controller.profiles::update,
                onRemove = controller.profiles::remove,
                health = com.ofit.app.profile.HealthDetails(
                    ageYears = heartAge,
                    maxHr = heartMaxHr,
                    weightKg = heartWeight,
                    ftpWatts = heartFtp,
                    sex = heartSex,
                    units = units,
                ),
                onHealth = { h ->
                    controller.heart.setAge(h.ageYears)
                    controller.heart.setMaxHr(h.maxHr)
                    controller.heart.setWeightKg(h.weightKg)
                    controller.heart.setFtpWatts(h.ftpWatts)
                    controller.heart.setSex(h.sex)
                    controller.settings.setUnits(h.units)
                },
                onBack = { onNavigate(AppScreen.Home) },
            )

            AppScreen.Browse -> com.ofit.app.browse.BrowseScreen(
                onTrail = { key -> onNavigate(AppScreen.Trails(key)) },
                workouts = workouts,
                community = libraryEntries,
                communityLoading = libraryLoading,
                history = historyEntries,
                youtubeIdFor = controller.workouts::youtubeIdFor,
                onLoadCommunity = { controller.library.loadLibrary(true) },
                onRun = { saved ->
                    controller.workouts.clearFinished()
                    onNavigate(AppScreen.Run(saved))
                },
                onSaveCommunity = controller.library::save,
                onFindVideo = {
                    videoTopic = ""
                    openSearch()
                },
                onBack = { onNavigate(AppScreen.Home) },
                onFindTopic = { query ->
                    videoTopic = query
                    controller.library.search(query)
                    openSearch()
                },
            )

            AppScreen.ManualControl -> {
                // Opening manual control connects, like a workout screen (spec 007).
                androidx.compose.runtime.DisposableEffect(Unit) {
                    controller.setWorkoutScreenOpen(true)
                    onDispose { controller.setWorkoutScreenOpen(false) }
                }
                ManualControlScreen(
                    state = state,
                    message = message,
                    devices = devices,
                    scanning = scanning,
                    limits = limits,
                    controller = controller,
                    onScan = onScan,
                    onOpenWorkouts = { onNavigate(AppScreen.Workouts) },
                    onBack = { onNavigate(AppScreen.Home) },
                )
            }

            AppScreen.History -> com.ofit.app.history.HistoryScreen(
                onRate = { e, stars, feel -> controller.history.rate(e.startedAtMillis, stars, feel) },
                entries = historyEntries,
                onDelete = controller.history::delete,
                onBack = { onNavigate(AppScreen.Home) },
                workouts = workouts,
                youtubeIdFor = controller.workouts::youtubeIdFor,
                onRepeat = { saved ->
                    controller.workouts.clearFinished()
                    onNavigate(AppScreen.Run(saved))
                },
            )

            // Devices: the treadmill and the heart-rate strap in one place (user request).
            AppScreen.HeartRate -> DevicesScreen(
                state = state,
                devices = devices,
                scanning = scanning,
                controller = controller,
                onScan = onScan,
                onBack = {
                    controller.heart.stopScan()
                    onNavigate(AppScreen.Home)
                },
            )

            AppScreen.Workouts -> WorkoutListScreen(
                rides = com.ofit.protocol.RideWorkouts.all,
                onPickRide = { program -> onNavigate(AppScreen.Ride(program)) },
                onVirtualRoutes = { onNavigate(AppScreen.Trails()) },
                onVideoRides = { onNavigate(AppScreen.RideVideos) },
                onSimulator = { onNavigate(AppScreen.BikeSimulator) },
                workouts = workouts,
                onNew = { template ->
                    onNavigate(
                        AppScreen.VisualEditor(
                            savedId = null,
                            name = if (template.name == "Blank") "New workout" else template.name,
                            steps = template.steps,
                            videoId = null,
                        ),
                    )
                },
                onDuplicate = { saved -> controller.workouts.duplicate(saved) },
                youtubeIdFor = controller.workouts::youtubeIdFor,
                onEdit = { saved ->
                    onNavigate(
                        AppScreen.VisualEditor(
                            savedId = saved.id,
                            name = saved.program.name,
                            steps = saved.program.steps,
                            videoId = controller.workouts.youtubeIdFor(saved.id),
                            program = saved.program,
                        ),
                    )
                },
                onDelete = { saved -> controller.workouts.delete(saved.id) },
                onRun = { saved ->
                    controller.workouts.clearFinished()
                    onNavigate(AppScreen.Run(saved))
                },
                onFindVideo = { openSearch() },
                onLibrary = { onNavigate(AppScreen.Library) },
                onShare = { saved -> controller.library.share(saved) },
                onBack = { onNavigate(AppScreen.Home) },
            )

            AppScreen.VideoSearch -> VideoSearchScreen(
                results = videoResults,
                searching = videoSearching,
                error = videoSearchError,
                analysis = analysis,
                onSearch = controller.library::search,
                onMakeWorkout = controller.library::analyse,
                onKeep = { done, share ->
                    controller.library.keep(done, share)
                    onNavigate(AppScreen.Workouts)
                },
                onDiscard = controller.library::clearAnalysis,
                initialQuery = videoTopic,
                hasOwnKey = hasGeminiKey,
                onMakeManual = { video ->
                    controller.library.clearAnalysis()
                    onNavigate(
                        AppScreen.VisualEditor(
                            savedId = null,
                            name = video.title.take(60),
                            steps = com.ofit.protocol.ProgramEdit.forVideo(video.durationSeconds, 4.8, 0.0),
                            videoId = video.id,
                        ),
                    )
                },
                onAddKey = {
                    aiKeyFrom = AppScreen.VideoSearch
                    onNavigate(AppScreen.AiKey)
                },
                onBack = {
                    controller.library.clearAnalysis()
                    onNavigate(searchFrom)
                },
            )

            AppScreen.Library -> LibraryScreen(
                entries = libraryEntries,
                loading = libraryLoading,
                error = libraryError,
                onLoad = controller.library::loadLibrary,
                onSave = controller.library::save,
                onRate = controller.library::rate,
                onReport = controller.library::report,
                onBack = { onNavigate(AppScreen.Workouts) },
                savedNames = workouts.map { it.program.name }.toSet(),
                onPlay = { entry ->
                    workouts.firstOrNull { it.program.name == entry.name }?.let { saved ->
                        controller.workouts.clearFinished()
                        onNavigate(AppScreen.Run(saved))
                    }
                },
                onRemove = if (controller.secrets.hasOwnerToken.collectAsState().value) {
                    { entry -> controller.secrets.ownerToken()?.let { controller.library.remove(entry, it) } }
                } else {
                    null
                },
            )

            is AppScreen.Editor -> WorkoutEditorScreen(
                saved = screen.saved,
                limits = limits,
                onSave = { program ->
                    controller.workouts.save(program)
                    onNavigate(AppScreen.Workouts)
                },
                onCancel = { onNavigate(AppScreen.Workouts) },
            )

            is AppScreen.VisualEditor -> VisualEditorScreen(
                initialName = screen.name,
                initialSteps = screen.steps,
                videoId = screen.videoId,
                initialVideoFile = screen.savedId?.let(controller.workouts::videoFileFor),
                initialProgram = screen.program,
                limits = limits,
                onSave = { program, videoId, videoFile ->
                    controller.workouts.saveEdited(screen.savedId, program, videoId, videoFile)
                    onNavigate(AppScreen.Workouts)
                },
                onBack = { onNavigate(AppScreen.Workouts) },
            )

            is AppScreen.Summary -> WorkoutSummaryScreen(
                entry = com.ofit.protocol.SummaryLookup.find(historyEntries, screen.name, screen.startedAfterMillis),
                onRate = { e, stars, feel -> controller.history.rate(e.startedAtMillis, stars, feel) },
                name = screen.name,
                onRepeat = workouts.firstOrNull { it.program.name == screen.name }?.let { saved ->
                    {
                        controller.workouts.clearFinished()
                        onNavigate(AppScreen.Run(saved))
                    }
                },
                onDone = { onNavigate(AppScreen.Home) },
                onHistory = { onNavigate(AppScreen.History) },
                // Saved by default; "Don't save" takes it out of History (and Health Connect) again.
                onDiscard = { e ->
                    controller.history.delete(e)
                    onNavigate(AppScreen.Home)
                },
                unsaved = controller.history.unsaved.collectAsState().value
                    ?.takeIf { it.name == screen.name && it.startedAtMillis >= screen.startedAfterMillis - com.ofit.protocol.SummaryLookup.SLACK_MILLIS },
                onSaveAnyway = controller.history::saveUnsaved,
            )

            is AppScreen.Run -> {
                if (askQuit) {
                    androidx.compose.material3.AlertDialog(
                        onDismissRequest = { askQuit = false },
                        title = { Text(stringResource(if (engine.isCoolingDown) R.string.end_cool_down else R.string.end_workout)) },
                        text = {
                            Text(
                                stringResource(
                                    when {
                                        engine.isCoolingDown -> R.string.end_workout_body
                                        engine.isRunning && !preview && !autoSpeed -> R.string.end_workout_body_auto
                                        engine.isRunning && !preview -> R.string.cool_down_body
                                        else -> R.string.end_workout_short_body
                                    },
                                ),
                            )
                        },
                        confirmButton = {
                            androidx.compose.material3.Button(
                                onClick = { askQuit = false; controller.workouts.end() },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFFDC2626)),
                            ) {
                                Text(
                                    stringResource(
                                        when {
                                            engine.isCoolingDown -> R.string.stop_the_belt
                                            engine.isRunning && !preview -> R.string.start_cool_down
                                            else -> R.string.end_workout_action
                                        },
                                    ),
                                )
                            }
                        },
                        dismissButton = { androidx.compose.material3.TextButton(onClick = { askQuit = false }) { Text(stringResource(R.string.keep_going)) } },
                    )
                }
                // When a workout ends (finished or quit), go to its summary.
                var wasActive by remember(screen.saved.id) { mutableStateOf(false) }
                // When the workout began, by the wall clock (not worked out from the program clock,
                // which runs slower or faster than real time at a matched video rate).
                var startedWall by remember(screen.saved.id) { mutableStateOf(0L) }
                androidx.compose.runtime.LaunchedEffect(engine.isActive, engine.isFinished) {
                    if (engine.isActive) {
                        if (!wasActive) startedWall = System.currentTimeMillis() - engine.totalElapsedMillis
                        wasActive = true
                    } else if (wasActive && (engine.isFinished || engine.state == com.ofit.protocol.WorkoutEngineState.ABANDONED)) {
                        wasActive = false
                        // The workout has stopped (finished, ended after the cool-down, or E-STOP):
                        // the runner's music stops with it (user request 2026-11-24).
                        com.ofit.app.workout.OutsideMusic.pause(context)
                        val since = startedWall.takeIf { it > 0 } ?: (System.currentTimeMillis() - engine.totalElapsedMillis)
                        onNavigate(AppScreen.Summary(since, screen.saved.program.name))
                    }
                }
                // Spec 007: the treadmill is connected while the workout screen is open, and let go
                // of when it closes and nothing is running.
                androidx.compose.runtime.DisposableEffect(Unit) {
                    controller.setWorkoutScreenOpen(true)
                    onDispose { controller.setWorkoutScreenOpen(false) }
                }
                // Intensity (P7): the profile's level, changeable before Start; the workout keeps its name.
                val intensityKey = controller.profiles.fileName("intensity", "json")
                var intensity by remember(screen.saved.id, intensityKey) { mutableStateOf(com.ofit.app.workout.IntensityStore.load(context, intensityKey)) }
                val intensitySuggestion = remember(screen.saved.id, intensity) {
                    com.ofit.protocol.Intensity.suggest(controller.history.entries.value, screen.saved.program.name, intensity)
                }
                val runSaved = remember(screen.saved, intensity, limits) {
                    val base = if (intensity == com.ofit.protocol.Intensity.Level.STANDARD) screen.saved
                    else screen.saved.copy(program = com.ofit.protocol.Intensity.apply(screen.saved.program, intensity).fitTo(limits))
                    // A video workout's last ten minutes are its cool-down, so it cools down inside its video
                    // (user 2026-11-25), whatever its length; the engine adds no second one after it.
                    if (controller.workouts.youtubeIdFor(base.id) != null) base.copy(program = com.ofit.protocol.CoolDown.withTail(base.program, limits)) else base
                }
                FitWorkoutScreen { WorkoutRunScreen(
                saved = runSaved,
                intensity = intensity,
                intensitySuggestion = intensitySuggestion,
                onIntensity = { level ->
                    intensity = level
                    com.ofit.app.workout.IntensityStore.save(context, intensityKey, level)
                },
                resumeAtMillis = screen.resumeAtMillis,
                land = screen.land,
                snapshot = engine,
                state = state,
                limits = limits,
                preview = preview,
                onPreviewChange = { on -> controller.workouts.setPreview(on) },
                hasSavedTreadmill = !controller.demo.value && !controller.workouts.noTreadmill.value && controller.savedDevice() != null,
                onNoTreadmill = controller::setNoTreadmill,
                onVideoHeld = controller.workouts::setVideoHeld,
                onHasVideo = { controller.workouts.hasVideo = it },
                startProblem = startProblem,
                onStart = {
                    if (preview) controller.workouts.start(runSaved.program)
                    else controller.whenConnected { controller.workouts.start(runSaved.program) }
                },
                onPause = { controller.workouts.pause() },
                onResume = { controller.workouts.resume() },
                onSkip = { controller.workouts.skip() },
                // Ending the cool-down needs no question: the belt is already at an easy walk (user
                // request 2026-11-24). Ending the workout itself still asks.
                onAbandon = { if (engine.isCoolingDown) controller.workouts.end() else askQuit = true },
                onSeek = controller.workouts::seekTo,
                playbackRate = playbackRate,
                onPlaybackRate = controller.workouts::setPlaybackRate,
                chosenRate = chosenRate,
                matchSpeed = matchSpeed,
                onMatchSpeed = controller.workouts::setMatchSpeed,
                autoSpeed = autoSpeed,
                onAutoSpeed = controller.workouts::setAutoSpeed,
                onOverrideSpeed = controller.workouts::overrideSpeed,
                onOverrideIncline = controller.workouts::overrideIncline,
                onResetToProgram = controller.workouts::resetToProgram,
                onResetSpeed = controller.workouts::resetSpeed,
                onResetIncline = controller.workouts::resetIncline,
                // E-STOP: stop the belt at once and end the program (no cool-down).
                onEmergencyStop = {
                    controller.stopWorkout()
                    controller.workouts.abandon()
                },
                onBack = { if (engine.isActive) askQuit = true else onNavigate(AppScreen.Workouts) },
                heartRate = heartRate,
                heartSummary = heartSummary,
                tiles = hudTiles,
                onTilesChange = controller.settings::setHudTiles,
                swapSides = hudSwapped,
                onSwapSides = controller.settings::toggleHudSwapped,
                coachStatus = coachStatus,
                coachNotice = coachNotice,
                onCoachStart = controller.coach::start,
                onCoachStop = { controller.coach.stop("Hold zone is off.") },
                coachLevel = coachLevel,
                onCoachLevel = { level ->
                    controller.heart.setCoachLevel(level)
                },
            ) }
            }
        }
    }
    }
    }
    }
}

/**
 * The home screen: find the treadmill and drive it by hand.
 */
@Composable
private fun HomeScreen(
    state: TreadmillState,
    message: String?,
    devices: List<Scanner.Device>,
    scanning: Boolean,
    limits: SafetyLimits,
    controller: TreadmillController,
    crash: String?,
    onDismissCrash: () -> Unit,
    onScan: () -> Unit,
    onOpenWorkouts: () -> Unit,
    units: UnitSystem,
    onUnits: (UnitSystem) -> Unit,
    onHeartRate: () -> Unit,
    onHistory: () -> Unit,
    profile: com.ofit.app.profile.Profile,
    onProfiles: () -> Unit,
    onBrowse: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            // Below the status bar: the title was drawn under the clock.
            .statusBarsPadding()
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // The hamburger menu: every screen, units and fullscreen.
            MenuButton()
            Spacer(Modifier.padding(start = 8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.greeting, profile.name),
                    style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color(0x99FFFFFF),
                )
            }
            Button(onClick = onBrowse) { Text(stringResource(R.string.browse_workouts)) }
            Spacer(Modifier.padding(start = 12.dp))
            // Tap the avatar to switch who is running.
            androidx.compose.foundation.layout.Box(
                Modifier
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .clickable(onClick = onProfiles),
            ) {
                com.ofit.app.profile.ProfileAvatar(profile, 48.dp)
            }
        }

        Spacer(Modifier.height(12.dp))

        if (crash != null) {
            CrashCard(crash = crash, onDismiss = onDismissCrash)
            Spacer(Modifier.height(12.dp))
        }

        if (message != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = message,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        val historyEntries by controller.history.entries.collectAsStateWithLifecycle()
        val savedWorkouts by controller.workouts.workouts.collectAsStateWithLifecycle()
        val communityEntries by controller.library.entries.collectAsStateWithLifecycle()
        // A workout OpenFit was running when it closed (P4), if worth picking up again.
        val homeContext = androidx.compose.ui.platform.LocalContext.current
        var resumeOffer by remember(savedWorkouts) {
            mutableStateOf(
                com.ofit.app.workout.ResumeStore.load(homeContext)
                    ?.takeIf { it.worthOffering(System.currentTimeMillis()) }
                    ?.let { point -> savedWorkouts.firstOrNull { it.id == point.workoutId }?.let { it to point } },
            )
        }
        val planKey = controller.profiles.fileName("plan", "json")
        HomeDashboard(
            state = state,
            treadmillName = if (controller.demo.collectAsState().value) "Demo treadmill" else controller.savedDevice()?.name,
            history = historyEntries,
            workouts = savedWorkouts,
            onConnect = controller::connectToSaved,
            onFindTreadmill = { onNavigate(AppScreen.HeartRate) },
            onOpenWorkout = { saved ->
                controller.workouts.clearFinished()
                onNavigate(AppScreen.Run(saved))
            },
            resume = resumeOffer,
            plan = remember(historyEntries, planKey) {
                com.ofit.app.workout.PlanStore.load(homeContext, planKey)?.let { com.ofit.protocol.TrainingPlans.status(it, historyEntries) }
            },
            onPlanStart = { program ->
                controller.workouts.clearFinished()
                onNavigate(AppScreen.Run(planOneOff(program, limits)))
            },
            onPlans = { onNavigate(AppScreen.Plans) },
            onResume = { saved, at ->
                resumeOffer = null
                controller.workouts.clearFinished()
                onNavigate(AppScreen.Run(saved, resumeAtMillis = at))
            },
            onDismissResume = {
                resumeOffer = null
                com.ofit.app.workout.ResumeStore.clear(homeContext)
            },
            onBrowse = onBrowse,
            onMyWorkouts = onOpenWorkouts,
            onFindVideo = { onNavigate(AppScreen.VideoSearch) },
            onHistory = { onNavigate(AppScreen.History) },
            onManual = { onNavigate(AppScreen.ManualControl) },
            onQuickStart = { onNavigate(AppScreen.QuickStart) },
            youtubeIdFor = controller.workouts::youtubeIdFor,
            onEdit = { saved ->
                onNavigate(
                    AppScreen.VisualEditor(
                        savedId = saved.id,
                        name = saved.program.name,
                        steps = saved.program.steps,
                        videoId = controller.workouts.youtubeIdFor(saved.id),
                        program = saved.program,
                    ),
                )
            },
            community = communityEntries,
            onLoadCommunity = { controller.library.loadLibrary(false) },
            onPlayTemplate = { template ->
                // A one-off like Quick start: not saved to My workouts, History records it when run. No
                // video, so it runs as a 3D trail and the scenery is chosen on the run screen before Start.
                val oneOff = com.ofit.app.data.SavedWorkout(
                    id = "template-" + template.name.lowercase().replace(' ', '-'),
                    program = com.ofit.protocol.WorkoutProgram(template.name, template.steps).fitTo(limits),
                    updatedAtMillis = System.currentTimeMillis(),
                )
                controller.workouts.clearFinished()
                onNavigate(AppScreen.Run(oneOff))
            },
            onTrail = { key -> onNavigate(AppScreen.Trails(key)) },
            onTemplate = { template ->
                onNavigate(
                    AppScreen.VisualEditor(
                        savedId = null,
                        name = if (template.name == "Blank") "New workout" else template.name,
                        steps = template.steps,
                        videoId = null,
                    ),
                )
            },
        )
    }
}

/**
 * The last crash, shown on the home screen.
 *
 * The trace is selectable so that it can be copied and sent on, which is the only practical way
 * to diagnose a crash on a phone with no debugger attached.
 */
@Composable
private fun CrashCard(crash: String, onDismiss: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.crash_recovery),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            SelectionContainer {
                Text(
                    text = crash,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(R.string.dismiss))
            }
        }
    }
}

/**
 * The connect screen: find the treadmill and take control of it.
 */
@Composable
private fun ConnectScreen(
    devices: List<Scanner.Device>,
    scanning: Boolean,
    onScan: () -> Unit,
    onConnect: (Scanner.Device) -> Unit,
    onOpenWorkouts: () -> Unit,
) {
    var picking by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Button(onClick = { picking = true; if (!scanning) onScan() }, modifier = Modifier.focusScrollReporter()) {
            Text(stringResource(R.string.look_for_equipment))
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.devices_instructions),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    if (picking) {
        // The devices found, in a popup so the list is easy to see (user 2026-11-27).
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.choose_equipment)) },
            text = {
                Column {
                    Text(
                        if (scanning) stringResource(R.string.devices_looking) else stringResource(R.string.devices_look_again_hint),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(10.dp))
                    if (devices.isEmpty()) Text(stringResource(R.string.nothing_found_yet), style = MaterialTheme.typography.bodyMedium)
                    LazyColumn(Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(devices) { device ->
                            Card(
                                onClick = { picking = false; onConnect(device) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = device.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (device.isConsole) FontWeight.Bold else FontWeight.Normal,
                                    )
                                    Text(
                                        text = buildString {
                                            if (device.isConsole) append(stringResource(R.string.devices_ifit_console)).append("  ")
                                            append(device.address)
                                            append("  ").append(stringResource(R.string.devices_signal, device.rssi))
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = onScan, enabled = !scanning) { Text(if (scanning) stringResource(R.string.devices_looking_short) else stringResource(R.string.devices_look_again)) } },
            dismissButton = { TextButton(onClick = { picking = false }) { Text(stringResource(R.string.close)) } },
        )
    }
}

/**
 * The control screen: live metrics, speed and incline, and the emergency stop.
 */
@Composable
private fun ControlScreen(
    state: TreadmillState,
    limits: SafetyLimits,
    controller: TreadmillController,
    onOpenWorkouts: () -> Unit,
) {
    val units = LocalUnits.current
    // The slider must not offer a value the machine will refuse. Starting the speed range at 0 let
    // the user drag below the treadmill's own floor, where checkSpeed refuses the target: the belt
    // stayed put and nothing said why. Clamped so a bad report cannot invert the range.
    val speedFloor = minOf(limits.machineMinSpeedKph ?: 0.0, limits.effectiveMaxSpeedKph)
    val inclineFloor = minOf(limits.machineMinInclinePercent ?: 0.0, limits.effectiveMaxInclinePercent)
    // Default to the floor rather than to zero: a zero target sits below the machine's minimum and
    // would be refused at Start.
    var speed by remember { mutableStateOf(state.targetSpeedKph ?: speedFloor) }
    var incline by remember { mutableStateOf(state.targetInclinePercent ?: inclineFloor) }
    var unlockHex by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatusCard(state, limits)

        // Start, stop and the emergency stop sit at the top, so they are on screen on every
        // device; at the bottom of a long screen they fell off a landscape tablet.
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(onClick = { controller.startWorkout(speed, incline) }) {
                Text(stringResource(R.string.start))
            }
            OutlinedButton(onClick = { controller.stopWorkout() }) {
                Text(stringResource(R.string.stop))
            }
            Button(
                onClick = { controller.stopWorkout() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.label_emergency_stop), fontWeight = FontWeight.Bold)
            }
        }

        MetricsRow(state)

        // The unlock is worked out from the handshake now, so typing one is a rare fallback: kept
        // out of the way under Advanced.
        var showAdvanced by remember { mutableStateOf(false) }
        if (state.readiness == MachineReadiness.LOCKED || state.readiness == MachineReadiness.UNKNOWN) {
            androidx.compose.material3.TextButton(onClick = { showAdvanced = !showAdvanced }) {
                Text(stringResource(if (showAdvanced) R.string.hide_advanced else R.string.advanced_unlock_prompt))
            }
        }
        if (showAdvanced && (state.readiness == MachineReadiness.LOCKED || state.readiness == MachineReadiness.UNKNOWN)) {
            OutlinedTextField(
                value = unlockHex,
                onValueChange = { unlockHex = it },
                label = { Text(stringResource(R.string.unlock_code_label)) },
                modifier = Modifier.fillMaxWidth().remoteTextField(),
            )
            Button(
                onClick = { controller.setUnlock(unlockHex) },
                enabled = unlockHex.isNotBlank(),
            ) {
                Text(stringResource(R.string.save_unlock))
            }
        }

        Button(
            onClick = { controller.takeControl() },
            enabled = state.readiness != MachineReadiness.ARMED,
        ) {
            Text(
                when (state.readiness) {
                    MachineReadiness.ARMED -> stringResource(R.string.ready_to_accept_commands)
                    MachineReadiness.LOCKED -> stringResource(R.string.unlock_treadmill)
                    else -> stringResource(R.string.take_control)
                },
            )
        }

        SliderRow(
            label = stringResource(R.string.speed),
            value = speed,
            range = speedFloor..limits.effectiveMaxSpeedKph,
            unit = units.speedUnit,
            shown = { units.speedFromKph(it) },
            // One keypress is one tenth of a display unit, the grid the value is rounded to.
            step = units.speedToKph(0.1),
            // Whole tenths in the user's unit, so 1.0 mph is exactly that.
            onValueChange = { speed = units.speedToKph(Math.round(units.speedFromKph(it) * 10) / 10.0) },
            // Only a running belt is sent a new speed; before Start the slider just picks one.
            onCommit = {
                if (state.workoutMode == WorkoutMode.RUNNING) {
                    controller.setSpeed(units.speedToKph(Math.round(units.speedFromKph(it) * 10) / 10.0))
                }
            },
        )

        SliderRow(
            label = stringResource(R.string.incline),
            value = incline,
            // The machine's own lowest incline (0 % on the T 6.5, which has no decline), in half-percent
            // steps: a slider value of -0.008 % was refused by the console.
            range = inclineFloor..limits.effectiveMaxInclinePercent,
            unit = "%",
            shown = { it },
            // Half a percent, the grid the value is rounded to.
            step = 0.5,
            onValueChange = { incline = Math.round(it * 2) / 2.0 },
            // The same half-percent steps the slider shows (it sent a raw 1.49 for "1.5").
            onCommit = { if (state.workoutMode == WorkoutMode.RUNNING) controller.setIncline(Math.round(it * 2) / 2.0) },
        )

        if (state.isFtms) SpeedCheckCard(state, controller)

        CeilingRow(
            label = stringResource(R.string.speed_ceiling),
            value = units.speedFromKph(limits.maxSpeedKph),
            unit = units.speedUnit,
            onChange = { controller.setMaxSpeed(units.speedToKph(it)) },
        )

        CeilingRow(
            label = stringResource(R.string.incline_ceiling),
            value = limits.maxInclinePercent,
            unit = "%",
            onChange = { controller.setMaxIncline(it) },
        )

        OutlinedButton(onClick = { controller.disconnect() }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_disconnect))
        }
    }
}

@Composable
private fun StatusCard(state: TreadmillState, limits: SafetyLimits) {
    val units = LocalUnits.current
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = when (state.readiness) {
                    MachineReadiness.ARMED -> stringResource(R.string.ready_to_accept_commands)
                    MachineReadiness.READ_ONLY -> stringResource(R.string.status_read_only)
                    MachineReadiness.LOCKED -> stringResource(R.string.status_locked)
                    MachineReadiness.UNLOCKED -> stringResource(R.string.status_unlocked)
                    MachineReadiness.BUSY_LOCAL -> stringResource(R.string.status_busy_local)
                    MachineReadiness.ERRORED -> stringResource(R.string.status_errored)
                    // Linked but the handshake is still running: "Not connected" here contradicted
                    // the "Connected" message above it (seen on the tablet).
                    MachineReadiness.UNKNOWN ->
                        if (state.connectionState == ConnectionState.CONNECTED) {
                            stringResource(R.string.status_connected_checking)
                        } else {
                            stringResource(R.string.status_not_connected)
                        }
                },
                style = MaterialTheme.typography.titleMedium,
            )
            state.deviceInfo?.serialNumber?.let {
                Text(stringResource(R.string.label_serial, it), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                text = stringResource(
                    R.string.status_ceiling,
                    units.speedText(limits.effectiveMaxSpeedKph),
                    "${limits.effectiveMaxInclinePercent} %",
                ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun MetricsRow(state: TreadmillState) {
    val units = LocalUnits.current
    val notReported = stringResource(R.string.not_reported)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Metric(stringResource(R.string.speed), state.displayedSpeedKph?.let { units.speedText(it) } ?: notReported)
                Metric(stringResource(R.string.incline), state.displayedInclinePercent?.let { "%.1f %%".format(it) } ?: notReported)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Metric(stringResource(R.string.time), state.elapsedSeconds?.let { formatDuration(it) } ?: notReported)
                Metric(stringResource(R.string.distance), state.distanceMeters?.let { units.distanceText(it.toDouble()) } ?: notReported)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Metric(stringResource(R.string.calories), state.calories?.let { "%.0f".format(it) } ?: notReported)
                Metric(stringResource(R.string.heart_rate), state.heartRateBpm?.let { "$it bpm" } ?: notReported)
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Double,
    range: ClosedFloatingPointRange<Double>,
    unit: String,
    shown: (Double) -> Double,
    step: Double,
    onValueChange: (Double) -> Unit,
    onCommit: (Double) -> Unit,
) {
    // The finish callback is created in an earlier composition, so it must read the latest value
    // from here, not from `value` (which sent 0 when the slider was let go).
    val latest = remember { DoubleArray(1) }
    latest[0] = value
    // Material3 moves the value by range / (steps + 1) per arrow key, and defaults to range / 100.
    // On a 0..15 % incline that is 0.15 %, which the half-percent rounding in onValueChange snaps
    // straight back to the same value, so the remote could never push the thumb off the floor.
    // Derive the count from the grid the value is rounded to, so one keypress is one visible step.
    val width = range.endInclusive - range.start
    val steps = if (step > 0.0 && width > 0.0) {
        (Math.round(width / step) - 1).toInt().coerceAtLeast(0)
    } else {
        0
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.slider_format, label, shown(value), unit), style = MaterialTheme.typography.titleSmall)
        Slider(
            modifier = Modifier.remoteSlider(),
            value = value.coerceIn(range.start, range.endInclusive).toFloat(),
            onValueChange = {
                latest[0] = it.toDouble()
                onValueChange(it.toDouble())
            },
            onValueChangeFinished = { onCommit(latest[0]) },
            valueRange = range.start.toFloat()..range.endInclusive.toFloat(),
            steps = steps,
        )
    }
}

/**
 * FTMS treadmills only: some read the km/h they are sent as mph and run too fast (issue #7). The
 * runner compares the two displays once, and OpenFit corrects the speed for that treadmill from then on.
 */
@Composable
private fun SpeedCheckCard(state: TreadmillState, controller: TreadmillController) {
    val units = LocalUnits.current
    val correction by controller.speedCorrection.collectAsStateWithLifecycle()
    var shown by remember(units) { mutableStateOf("") }
    // A decimal comma is as good as a point.
    val entered = shown.replace(',', '.').toDoubleOrNull()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.speed_check), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.speed_check_body, units.speedUnit),
                style = MaterialTheme.typography.bodySmall,
            )
            if (!correction.isNone) {
                Text(
                    stringResource(R.string.speed_check_corrected, correction.command),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = shown,
                    onValueChange = { shown = it },
                    label = { Text(stringResource(R.string.speed_check_shows, units.speedUnit)) },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
                    ),
                    modifier = Modifier.weight(1f).remoteTextField(),
                )
                Button(
                    enabled = entered != null && state.workoutMode == WorkoutMode.RUNNING,
                    onClick = { entered?.let { controller.correctSpeed(units.speedToKph(it)) }; shown = "" },
                ) { Text(stringResource(R.string.action_correct)) }
                if (!correction.isNone) OutlinedButton(onClick = controller::clearSpeedCorrection) { Text(stringResource(R.string.action_remove)) }
            }
        }
    }
}

@Composable
private fun CeilingRow(
    label: String,
    value: Double,
    unit: String,
    onChange: (Double) -> Unit,
) {
    var text by remember(unit) { mutableStateOf("%.1f".format(value)) }
    OutlinedTextField(
        value = text,
        onValueChange = {
            text = it
            it.toDoubleOrNull()?.let(onChange)
        },
        label = { Text(stringResource(R.string.ceiling_row_label, label, unit)) },
        modifier = Modifier.fillMaxWidth().remoteTextField(),
        singleLine = true,
    )
}

private fun formatDuration(seconds: Long): String {
    val minutes = seconds / 60
    val rest = seconds % 60
    return "%d:%02d".format(minutes, rest)
}


/**
 * Manual control (moved off Home): connect or find a treadmill, then Start/Stop and sliders.
 * Spec 007 still applies: the belt only takes commands during a run started here.
 */
@Composable
private fun ManualControlScreen(
    state: TreadmillState,
    message: String?,
    devices: List<Scanner.Device>,
    scanning: Boolean,
    limits: SafetyLimits,
    controller: TreadmillController,
    onScan: () -> Unit,
    onOpenWorkouts: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp),
    ) {
        ScreenHeader(stringResource(R.string.screen_manual_control), stringResource(R.string.screen_manual_control_sub), onBack = onBack)
        Spacer(Modifier.height(12.dp))
        if (message != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(text = message, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
        }
        if (state.connectionState == ConnectionState.CONNECTED) {
            ControlScreen(
                state = state,
                limits = limits,
                controller = controller,
                onOpenWorkouts = onOpenWorkouts,
            )
        } else {
            // Scrolls: on a phone on its side the card alone fills the screen (issue #6).
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                controller.savedDevice()?.let { saved ->
                    TreadmillHero(name = saved.name, limits = limits, onConnect = controller::connectToSaved)
                    Spacer(Modifier.height(16.dp))
                }
                ConnectScreen(
                    devices = devices,
                    scanning = scanning,
                    onScan = onScan,
                    onConnect = controller::connect,
                    onOpenWorkouts = onOpenWorkouts,
                )
            }
        }
    }
}

/**
 * After a workout: its numbers and charts (the History entry), or a short note when it ran under a
 * minute and so was not kept.
 */
@Composable
private fun WorkoutSummaryScreen(
    entry: com.ofit.protocol.HistoryEntry?,
    onRate: (com.ofit.protocol.HistoryEntry, Int?, String?) -> Unit = { _, _, _ -> },
    name: String,
    onDone: () -> Unit,
    onHistory: () -> Unit,
    onRepeat: (() -> Unit)? = null,
    onDiscard: ((com.ofit.protocol.HistoryEntry) -> Unit)? = null,
    /** A workout under a minute that was not saved, offered with "Save anyway". */
    unsaved: com.ofit.protocol.HistoryEntry? = null,
    onSaveAnyway: () -> Unit = {},
) {
    // The History entry is written a moment after the workout ends; wait briefly for it.
    var waited by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2_500)
        waited = true
    }
    val units = com.ofit.app.settings.LocalUnits.current
    when {
        entry != null -> com.ofit.app.history.WorkoutDetail(
            entry, units, onClose = onDone, title = stringResource(R.string.workout_summary), onRepeat = onRepeat,
            onRate = { stars, feel -> onRate(entry, stars, feel) },
            onDiscard = onDiscard?.let { discard -> { discard(entry) } },
        )
        !waited -> androidx.compose.foundation.layout.Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.CircularProgressIndicator()
        }
        else -> androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
          com.ofit.app.ui.BackButton(onClick = onDone, modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp))
          Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.workout_not_saved_short))
            if (unsaved != null) {
                Spacer(Modifier.height(12.dp))
                androidx.compose.material3.OutlinedButton(onClick = onSaveAnyway) { Text(stringResource(R.string.save_anyway)) }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                androidx.compose.material3.Button(onClick = onDone) { Text(stringResource(R.string.done)) }
                androidx.compose.material3.OutlinedButton(onClick = onHistory) { Text(stringResource(R.string.history)) }
            }
        }
        }
    }
}

/** Devices shows the treadmill and the heart-rate monitor side by side from this width. */
private const val TWO_COLUMN_WIDTH_DP = 840

/**
 * Devices: the treadmill on the left (its state, connect, "No treadmill", and the scan for another),
 * the heart-rate strap on the right (strap, zones, Hold zone).
 */
@Composable
private fun DevicesScreen(
    state: TreadmillState,
    devices: List<Scanner.Device>,
    scanning: Boolean,
    controller: TreadmillController,
    onScan: () -> Unit,
    onBack: () -> Unit,
) {
    val noTreadmill by controller.workouts.noTreadmill.collectAsStateWithLifecycle()
    val demo by controller.demo.collectAsStateWithLifecycle()
    val saved = controller.savedDevice()
    val connected = state.connectionState == ConnectionState.CONNECTED
    val findEquipment: @Composable () -> Unit = {
        ConnectScreen(
            devices = devices,
            scanning = scanning,
            onScan = onScan,
            onConnect = controller::connect,
            onOpenWorkouts = {},
        )
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            // The whole page scrolls: on a phone on its side only the first card fitted, and
            // "Look for equipment" could not be reached (issue #6).
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(stringResource(R.string.screen_devices), stringResource(R.string.screen_devices_sub), onBack = onBack)
        val treadmillSide: @Composable (Modifier) -> Unit = { side ->
            Column(side, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.treadmill_label), style = MaterialTheme.typography.labelLarge, color = androidx.compose.ui.graphics.Color(0x99FFFFFF))
                // The treadmill as a hero card, in Home's style (Lane 1b "exciting screen" pass).
                val accent = MaterialTheme.colorScheme.primary
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                        .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(accent.copy(alpha = 0.40f), androidx.compose.ui.graphics.Color(0xFF1C1A22))))
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.foundation.layout.Box(
                                Modifier.size(80.dp).clip(androidx.compose.foundation.shape.CircleShape).background(accent.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                androidx.compose.material3.Icon(
                                    if (connected) androidx.compose.material.icons.Icons.Filled.BluetoothConnected else androidx.compose.material.icons.Icons.Filled.Bluetooth,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(40.dp),
                                )
                            }
                            Spacer(Modifier.width(20.dp))
                            Column(Modifier.weight(1f)) {
                                Text(if (demo) stringResource(R.string.demo_treadmill) else saved?.name ?: stringResource(R.string.no_treadmill_set_up), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    when {
                                        demo -> stringResource(R.string.simulated_description)
                                        saved == null -> stringResource(R.string.look_for_below)
                                        connected -> stringResource(R.string.connected)
                                        state.connectionState == ConnectionState.CONNECTING -> stringResource(R.string.connecting)
                                        else -> stringResource(R.string.not_connected_openfit)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            if (saved != null && !connected && !noTreadmill && !demo) {
                                Button(
                                    onClick = controller::connectToSaved,
                                    modifier = Modifier.focusScrollReporter(),
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = androidx.compose.ui.graphics.Color.White,
                                        contentColor = androidx.compose.ui.graphics.Color.Black,
                                    ),
                                ) { Text(stringResource(R.string.connect_now), fontWeight = FontWeight.Bold) }
                            }
                        }
                        // The demo treadmill has no switch here (it is turned on from adb); while it is
                        // on, this lets it be turned off.
                        if (demo) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(stringResource(R.string.demo_treadmill), style = MaterialTheme.typography.titleMedium)
                                    Text(stringResource(R.string.demo_treadmill_body), style = MaterialTheme.typography.bodySmall)
                                }
                                androidx.compose.material3.Switch(
                                    checked = true,
                                    onCheckedChange = { controller.setDemoTreadmill(false) },
                                    modifier = Modifier.focusScrollReporter(),
                                )
                            }
                        }
                }
                // Nothing set up yet: finding the treadmill is what this screen is for, so it comes first.
                if (saved == null) findEquipment()
                Row(
                    Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp)).background(androidx.compose.ui.graphics.Color(0xFF1C1A22)).padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.no_equipment), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.no_equipment_desc), style = MaterialTheme.typography.bodySmall)
                        }
                        androidx.compose.material3.Switch(
                            checked = noTreadmill,
                            enabled = !demo,
                            onCheckedChange = { controller.setNoTreadmill(it) },
                            modifier = Modifier.focusScrollReporter(),
                        )
                }
                val shareFtms by controller.shareFtms.collectAsStateWithLifecycle()
                val ftmsStatus by controller.ftms.status.collectAsStateWithLifecycle()
                val ftmsListeners by controller.ftms.listeners.collectAsStateWithLifecycle()
                Row(
                    Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp)).background(androidx.compose.ui.graphics.Color(0xFF1C1A22)).padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.misc_share_zwift), style = MaterialTheme.typography.titleMedium)
                        Text(
                            when {
                                !shareFtms -> stringResource(R.string.ftms_desc_off)
                                ftmsStatus == com.ofit.app.share.FtmsServer.Status.UNSUPPORTED -> stringResource(R.string.ftms_desc_unsupported)
                                ftmsStatus == com.ofit.app.share.FtmsServer.Status.BLUETOOTH_OFF -> stringResource(R.string.ftms_desc_bluetooth_off)
                                ftmsStatus == com.ofit.app.share.FtmsServer.Status.FAILED -> stringResource(R.string.ftms_desc_failed)
                                ftmsListeners > 0 -> stringResource(R.string.ftms_desc_sharing, ftmsListeners, if (ftmsListeners == 1) "" else "y")
                                else -> stringResource(R.string.ftms_desc_waiting)
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    val ctx = androidx.compose.ui.platform.LocalContext.current
                    // Android 12+ needs "advertise" permission before the tablet can be found.
                    val askAdvertise = androidx.activity.compose.rememberLauncherForActivityResult(
                        androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
                    ) { granted -> if (granted) controller.setShareFtms(true) else controller.showMessage(ctx.getString(R.string.ftms_permission_needed)) }
                    androidx.compose.material3.Switch(checked = shareFtms, onCheckedChange = { on ->
                        val needs = on && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
                            androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.BLUETOOTH_ADVERTISE) !=
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                        if (needs) askAdvertise.launch(android.Manifest.permission.BLUETOOTH_ADVERTISE) else controller.setShareFtms(on)
                    }, modifier = Modifier.focusScrollReporter())
                }
                if (saved != null) {
                    Text(stringResource(R.string.label_another_treadmill), style = MaterialTheme.typography.titleMedium)
                    findEquipment()
                }
            }
        }
        val heartSide: @Composable (Modifier) -> Unit = { side ->
            Column(side) {
                com.ofit.app.heart.HeartRateScreen(manager = controller.heart, onBack = onBack, embedded = true)
            }
        }
        // Side by side only where both fit; a phone gets one column, the treadmill first.
        if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= TWO_COLUMN_WIDTH_DP) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                // Groups, so a remote's Down goes through one column before it crosses to the other.
                treadmillSide(Modifier.weight(1f).focusGroup())
                heartSide(Modifier.weight(1f).focusGroup())
            }
        } else {
            treadmillSide(Modifier.fillMaxWidth())
            heartSide(Modifier.fillMaxWidth())
        }
    }
}

/**
 * Manual control's treadmill card, in Home's style: a big picture of the machine, its name, what it
 * can do, and a white Connect pill. Connecting only watches the treadmill; nothing moves until a run
 * is started.
 */
@Composable
private fun TreadmillHero(name: String, limits: SafetyLimits, onConnect: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    val units = com.ofit.app.settings.LocalUnits.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.45f), androidx.compose.ui.graphics.Color(0xFF16161C), androidx.compose.ui.graphics.Color(0xFF0D0D0D)),
                ),
            )
            .padding(horizontal = 36.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .size(150.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(androidx.compose.ui.graphics.Color(0x1FFFFFFF)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                androidx.compose.material.icons.Icons.AutoMirrored.Filled.DirectionsRun,
                contentDescription = null,
                tint = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.size(84.dp),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.your_treadmill), color = accent, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text(name, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color.White)
            Text(
                "Up to ${units.speedText(limits.effectiveMaxSpeedKph)} · incline " +
                    "${"%.0f".format(limits.machineMinInclinePercent ?: 0.0)} to ${"%.0f".format(limits.effectiveMaxInclinePercent)} %",
                color = androidx.compose.ui.graphics.Color(0xCCFFFFFF),
                fontSize = 17.sp,
            )
            Text(
                "Not connected. Connecting only watches the treadmill; nothing moves until you start. " +
                    "OpenFit lets go after 5 minutes with no workout.",
                color = androidx.compose.ui.graphics.Color(0x99FFFFFF),
                fontSize = 14.sp,
            )
        }
        Row(
            Modifier
                .height(64.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(32.dp))
                .background(androidx.compose.ui.graphics.Color(0xFFF5F7F8))
                .clickable(onClick = onConnect)
                .padding(horizontal = 30.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                androidx.compose.material.icons.Icons.Filled.Bluetooth,
                contentDescription = null,
                tint = androidx.compose.ui.graphics.Color(0xFF0D0D0D),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.connect_now), color = androidx.compose.ui.graphics.Color(0xFF0D0D0D), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}


/** A training plan session as a one-off workout: not saved to My workouts; History records it by name. */
private fun planOneOff(program: com.ofit.protocol.WorkoutProgram, limits: com.ofit.protocol.SafetyLimits) =
    com.ofit.app.data.SavedWorkout(id = "plan-session", program = program.fitTo(limits), updatedAtMillis = System.currentTimeMillis())

/**
 * A series workout as a one-off: not saved to My workouts; History records it by name. Each gets an
 * id of its own ([seriesVideoKey]), so the video found for its place stays with that workout.
 */
private fun seriesOneOff(workout: com.ofit.protocol.Series.Workout, limits: com.ofit.protocol.SafetyLimits) =
    com.ofit.app.data.SavedWorkout(
        id = com.ofit.app.workout.seriesWorkoutId(workout),
        program = workout.program.fitTo(limits),
        updatedAtMillis = System.currentTimeMillis(),
    )

/**
 * Start a series workout. With no video yet, first look for a walking video of its place (user
 * request 2026-12-11: a different city every workout) and keep it for that workout. With no search
 * available (no key or server) or nothing found within a few seconds, it starts without a video,
 * as any other workout does, and one can be picked on the workout screen.
 */
private fun startSeriesWorkout(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    workout: com.ofit.protocol.Series.Workout,
    limits: com.ofit.protocol.SafetyLimits,
    onNavigate: (AppScreen) -> Unit,
) {
    val saved = seriesOneOff(workout, limits)
    val prefs = context.getSharedPreferences("ofit_videos", android.content.Context.MODE_PRIVATE)
    // A series that names its video (one made from saved workouts) uses it as it is.
    if (prefs.getString("yt:" + saved.id, null) == null && workout.videoId != null) {
        prefs.edit().putString("yt:" + saved.id, workout.videoId).apply()
    }
    val place = workout.place
    if (place == null || prefs.getString("yt:" + saved.id, null) != null) {
        onNavigate(AppScreen.Run(saved))
        return
    }
    android.widget.Toast.makeText(context, context.getString(R.string.finding_walk, place.name), android.widget.Toast.LENGTH_SHORT).show()
    scope.launch {
        val api = com.ofit.app.library.LibraryApi.shared
        val needed = saved.program.totalDurationSeconds
        // Only a video whose title names the place and is a walk, not a drive or a drone flight
        // (TourVideos); a second, plainer search if the first finds none.
        suspend fun look(query: String) = if (api == null) null else kotlinx.coroutines.withTimeoutOrNull(12_000) {
            runCatching { api.search(query) }.getOrDefault(emptyList())
        }.orEmpty().map { com.ofit.protocol.TourVideos.Hit(it.id, it.title, it.durationSeconds) }
            .let { com.ofit.protocol.TourVideos.choose(it, place, needed) }
        val pick = look(place.videoQuery) ?: look("${place.name} ${place.country} walk")
        if (pick != null) {
            prefs.edit().putString("yt:" + saved.id, pick.id).apply()
            android.util.Log.i("ofit-series", "${place.name}: ${pick.title} (${pick.durationSeconds} s)")
        } else {
            android.widget.Toast.makeText(context, "No video found for ${place.name}; you can pick one on the workout screen.", android.widget.Toast.LENGTH_LONG).show()
        }
        onNavigate(AppScreen.Run(saved))
    }
}
