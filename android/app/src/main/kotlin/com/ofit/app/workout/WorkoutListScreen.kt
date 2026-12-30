package com.ofit.app.workout
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.ofit.app.R

import com.ofit.app.ui.sidewaysWhereNarrow
import com.ofit.app.ui.theme.remoteTextField
import androidx.compose.runtime.collectAsState
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import com.ofit.app.ui.MenuButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ofit.app.data.SavedWorkout

/**
 * The list of saved workout programs.
 *
 * A program is a list of speed and incline steps. It is stored on the device, so it is available
 * with no network and no account.
 */
@Composable
fun WorkoutListScreen(
    workouts: List<SavedWorkout>,
    /** Start a new workout from a template (see WorkoutTemplates), in the editor. */
    onNew: (com.ofit.protocol.WorkoutTemplates.Template) -> Unit,
    onEdit: (SavedWorkout) -> Unit,
    onDelete: (SavedWorkout) -> Unit,
    onRun: (SavedWorkout) -> Unit,
    /** The ride workouts, shown with the runs and filterable by sport (user 2026-11-26). */
    rides: List<com.ofit.protocol.RideProgram> = emptyList(),
    onPickRide: (com.ofit.protocol.RideProgram) -> Unit = {},
    onVirtualRoutes: (() -> Unit)? = null,
    onVideoRides: (() -> Unit)? = null,
    onSimulator: (() -> Unit)? = null,
    onFindVideo: () -> Unit,
    onLibrary: () -> Unit,
    onShare: (SavedWorkout) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    youtubeIdFor: (String) -> String? = { null },
    onDuplicate: (SavedWorkout) -> Unit = {},
) {
    var sport by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(lastSport) }
    var ridesMenu by remember { mutableStateOf(false) }
    var confirmShare by remember { mutableStateOf<SavedWorkout?>(null) }
    var choosingTemplate by remember { mutableStateOf(false) }
    // P6: a GPX route file becomes an incline workout, opened in the editor to set the pace.
    val gpxContext = androidx.compose.ui.platform.LocalContext.current
    var pendingRoute by remember { mutableStateOf<com.ofit.protocol.GpxRoute.Route?>(null) }
    fun openRoute(route: com.ofit.protocol.GpxRoute.Route) {
        // Its real shape for the 3D trail map, kept under the workout's name (WorldRoute).
        WorldRoute.save(gpxContext, route.name, com.ofit.protocol.GpxRoute.outline(route))
        onNew(com.ofit.protocol.WorkoutTemplates.Template(route.name, "From a GPX route", com.ofit.protocol.GpxRoute.steps(route, speedKph = 5.0)))
    }
    pendingRoute?.let { route ->
        AlertDialog(
            onDismissRequest = { pendingRoute = null },
            title = { Text(stringResource(R.string.workout_list_one_way_or_back)) },
            text = {
                Text(stringResource(R.string.workout_list_one_way_body, com.ofit.protocol.GpxRoute.endGapMeters(route) / 1000))
            },
            confirmButton = {
                TextButton(onClick = { pendingRoute = null; openRoute(com.ofit.protocol.GpxRoute.outAndBack(route)) }) { Text(stringResource(R.string.workout_list_there_and_back)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRoute = null; openRoute(route) }) { Text(stringResource(R.string.workout_list_one_way)) }
            },
        )
    }
    val pickGpx = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val text = gpxContext.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
            val fileName = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Imported route"
            val route = com.ofit.protocol.GpxRoute.parse(text, fallbackName = fileName)
            com.ofit.protocol.GpxRoute.steps(route, speedKph = 5.0) // fails early on a route too short
            route
        }.onSuccess { route ->
            // A one-way route can be walked out and back (an idea from the STRIDE project).
            if (com.ofit.protocol.GpxRoute.isOneWay(route)) pendingRoute = route else openRoute(route)
        }.onFailure { e ->
            android.widget.Toast.makeText(
                gpxContext,
                (e as? com.ofit.protocol.GpxRoute.GpxException)?.message ?: "Could not read that file as GPX.",
                android.widget.Toast.LENGTH_LONG,
            ).show()
        }
    }
    if (choosingTemplate) {
        AlertDialog(
            onDismissRequest = { choosingTemplate = false },
            title = { Text(stringResource(R.string.workout_list_new_workout)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.workout_list_start_from_template), color = Muted)
                    Card(
                        Modifier.fillMaxWidth().clickable {
                            choosingTemplate = false
                            pickGpx.launch(arrayOf("application/gpx+xml", "application/xml", "text/xml", "application/octet-stream", "*/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(stringResource(R.string.workout_list_from_gpx), fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.workout_list_gpx_description), style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                    }
                    com.ofit.protocol.WorkoutTemplates.all.forEach { template ->
                        Card(
                            Modifier.fillMaxWidth().clickable { choosingTemplate = false; onNew(template) },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                com.ofit.app.browse.WorkoutArt(
                                    null,
                                    template.steps,
                                    MaterialTheme.colorScheme.primary,
                                    Modifier.width(120.dp).height(56.dp).clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(stringResource(templateNameRes(template.name)), fontWeight = FontWeight.Bold)
                                    Text(stringResource(templateDescRes(template.name)), style = MaterialTheme.typography.bodySmall, color = Muted)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { choosingTemplate = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    var confirmDelete by remember { mutableStateOf<SavedWorkout?>(null) }
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf("Recent") }
    // Filters, like Community's: with a video, under 20 minutes, 40 minutes or more.
    var filter by remember { mutableStateOf("All") }
    val listContext = androidx.compose.ui.platform.LocalContext.current
    val favourites by Favourites.ids(listContext).collectAsState()
    var levelFilter by remember { mutableStateOf(LEVEL_FILTERS[0]) }
    var kindFilter by remember { mutableStateOf(KIND_FILTERS[0]) }
    val units = com.ofit.app.settings.LocalUnits.current
    val accent = MaterialTheme.colorScheme.primary

    confirmShare?.let { saved ->
        AlertDialog(
            onDismissRequest = { confirmShare = null },
            title = { Text(stringResource(R.string.workout_list_share)) },
            text = { Text(stringResource(R.string.workout_list_share_body, saved.program.name)) },
            confirmButton = { Button(onClick = { confirmShare = null; onShare(saved) }) { Text(stringResource(R.string.action_share)) } },
            dismissButton = { TextButton(onClick = { confirmShare = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    if (ridesMenu) {
        AlertDialog(
            onDismissRequest = { ridesMenu = false },
            title = { Text(stringResource(R.string.ride_routes_and_rides)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Titles and blurbs are resources, not literals: this dialog is opened from the
                    // Treningi screen, whose whole point is that Polish reads Polish.
                    onVirtualRoutes?.let { go ->
                        RoutesMenuRow(stringResource(R.string.label_virtual_routes), stringResource(R.string.ride_routes_virtual_desc)) {
                            ridesMenu = false; go()
                        }
                    }
                    onVideoRides?.let { go ->
                        RoutesMenuRow(stringResource(R.string.label_video_rides), stringResource(R.string.ride_routes_video_rides_desc)) {
                            ridesMenu = false; go()
                        }
                    }
                    onSimulator?.let { go ->
                        RoutesMenuRow(stringResource(R.string.screen_bike_simulator), stringResource(R.string.ride_routes_simulator_desc)) {
                            ridesMenu = false; go()
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { ridesMenu = false }) { Text(stringResource(R.string.action_close)) } },
        )
    }
    confirmDelete?.let { saved ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text(stringResource(R.string.delete_workout_confirm, saved.program.name)) },
            text = { Text(stringResource(R.string.delete_workout_warning)) },
            confirmButton = {
                TextButton(onClick = { confirmDelete = null; onDelete(saved) }) { Text(stringResource(R.string.action_delete), color = Danger) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text(stringResource(R.string.workout_list_keep)) } },
        )
    }

    // The titles the rider actually sees, so search and sort follow the language rather than the
    // protocol's canonical English name (the same fix RidesScreen uses).
    val rideTitles = rides.associateWith { RideLabels.programTitle(it) }
    val shownRuns = if (sport == "Ride") emptyList() else workouts
        .filter { query.isBlank() || it.program.name.contains(query.trim(), ignoreCase = true) }
        .filter {
            when (filter) {
                "With video" -> youtubeIdFor(it.id) != null
                "Favourites" -> it.id in favourites
                "Under 20 min" -> it.program.totalDurationSeconds < 20 * 60
                "40 min +" -> it.program.totalDurationSeconds >= 40 * 60
                else -> true
            }
        }
        .filter { com.ofit.protocol.WorkoutRating.of(it.program).matches(levelFilter, kindFilter) }
    val shownRides = if (sport == "Run" || filter == "With video" || filter == "Favourites" || kindFilter != KIND_FILTERS[0]) emptyList() else rides
        .filter { query.isBlank() || (rideTitles[it] ?: it.name).contains(query.trim(), ignoreCase = true) }
        .filter {
            when (filter) {
                "Under 20 min" -> it.totalDurationSeconds < 20 * 60
                "40 min +" -> it.totalDurationSeconds >= 40 * 60
                else -> true
            }
        }
        .filter { levelFilter == LEVEL_FILTERS[0] || levelFilter == rideLevel(it) }
    val shown: List<Any> = (shownRuns + shownRides).let { list ->
        fun nameOf(x: Any): String {
            val name = when (x) {
                is SavedWorkout -> x.program.name
                is com.ofit.protocol.RideProgram -> rideTitles[x] ?: x.name
                else -> ""
            }
            return name.lowercase()
        }
        fun secs(x: Any) = if (x is SavedWorkout) x.program.totalDurationSeconds else (x as com.ofit.protocol.RideProgram).totalDurationSeconds
        when (sort) {
            "Name" -> list.sortedBy { nameOf(it) }
            "Shortest" -> list.sortedBy { secs(it) }
            "Longest" -> list.sortedByDescending { secs(it) }
            else -> list.sortedByDescending { (it as? SavedWorkout)?.updatedAtMillis ?: Long.MIN_VALUE }
        }
    }

    // A phone on its side is so short that the header and the filters left the list no room: there they
    // scroll away with it. They stay part of the grid even when nothing matches, so that the search
    // field is not rebuilt, and the keyboard shut, in the middle of a word.
    val short = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < SHORT_SCREEN_DP
    val top: @Composable () -> Unit = {
        // Header: title, count and the main actions, kept compact.
        com.ofit.app.ui.ScreenHeader(
            stringResource(R.string.workout_list_title),
            stringResource(R.string.workout_list_subtitle, workouts.size, rides.size),
            onBack = onBack,
            manyActions = true,
        ) {
            Button(onClick = { choosingTemplate = true }) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.series_new))
            }
            OutlinedButton(onClick = onFindVideo) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.workout_list_from_video))
            }
            OutlinedButton(onClick = onLibrary) {
                Icon(Icons.Filled.Public, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.label_community))
            }
            if (onVirtualRoutes != null) OutlinedButton(onClick = { ridesMenu = true }) {
                Icon(Icons.Filled.Terrain, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.label_routes))
            }
        }

        // Search, filters and sort: one row that scrolls sideways rather than wrapping, the way the
        // Serie screen's filters do. Together they are far wider than a phone or a TV viewport, so a
        // FlowRow pushed the sort pills onto lines of their own, and Polish "Najkrótsze" and
        // "Najdłuższe" are wider than the English and made that worse. A scrollable Row keeps every
        // pill composed and brings the focused one into view, so a TV remote still reaches them all.
        Row(Modifier.sidewaysWhereNarrow(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.workout_list_search)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.widthIn(min = 200.dp, max = 260.dp).remoteTextField(),
            )
            listOf(
                "All" to R.string.filter_all,
                "Favourites" to R.string.filter_favourites,
                "With video" to R.string.filter_with_video,
                "Under 20 min" to R.string.filter_under_20_min,
                "40 min +" to R.string.filter_40_min_plus,
            ).forEach { (option, labelRes) ->
                androidx.compose.material3.FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(stringResource(labelRes)) })
            }
            Spacer(Modifier.width(14.dp))
            listOf(
                "Recent" to R.string.sort_recent,
                "Name" to R.string.sort_name,
                "Shortest" to R.string.sort_shortest,
                "Longest" to R.string.sort_longest,
            ).forEach { (option, labelRes) ->
                val on = option == sort
                Text(
                    stringResource(labelRes),
                    maxLines = 1,
                    softWrap = false,
                    color = if (on) Ink else Color.White,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (on) accent else Color(0x1AFFFFFF))
                        .clickable { sort = option }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
        // Sport, effort and type: the same one scrollable row, so "Bieg" and "Bieg-spacer" stay
        // beside "Spacer" instead of falling onto a line of their own.
        Row(Modifier.sidewaysWhereNarrow(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                "All" to R.string.filter_all,
                "Run" to R.string.sport_run,
                "Ride" to R.string.sport_ride,
            ).forEach { (option, labelRes) ->
                androidx.compose.material3.FilterChip(selected = sport == option, onClick = { sport = option; lastSport = option }, label = { Text(stringResource(labelRes)) })
            }
            Spacer(Modifier.width(14.dp))
            LEVEL_FILTERS.forEach { option ->
                androidx.compose.material3.FilterChip(selected = levelFilter == option, onClick = { levelFilter = option }, label = { Text(stringResource(levelFilterLabelRes(option))) })
            }
            Spacer(Modifier.width(14.dp))
            KIND_FILTERS.forEach { option ->
                androidx.compose.material3.FilterChip(selected = kindFilter == option, onClick = { kindFilter = option }, label = { Text(stringResource(kindFilterLabelRes(option))) })
            }
        }
    }
    val nothing: @Composable () -> Unit = {
        if (workouts.isEmpty() && sport == "Run") {
            Column(
                Modifier.fillMaxWidth().padding(top = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(stringResource(R.string.no_workouts_yet), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.workout_list_build_timeline))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { choosingTemplate = true }) { Text(stringResource(R.string.workout_list_new_workout)) }
                    OutlinedButton(onClick = onFindVideo) { Text(stringResource(R.string.workout_list_from_video)) }
                }
            }
        } else {
            Text(if (query.isBlank()) stringResource(R.string.no_workouts_match_filters) else stringResource(R.string.nothing_matches_query, query), style = MaterialTheme.typography.bodyLarge)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            // Tighter than the 16.dp/14.dp this had: every dp taken off the header and the filter
            // rows is a dp the grid gets, and the grid has to fit a whole tile or its buttons are
            // unreachable by remote. See TILE_PICTURE_HEIGHT.
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!short) top()
        if (!short && shown.isEmpty()) {
            nothing()
            return@Column
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 340.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
        ) {
            if (short) {
                item(key = "top", span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) { top() }
                }
                if (shown.isEmpty()) {
                    item(key = "nothing", span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) { nothing() }
                }
            }
            gridItems(shown, key = { if (it is SavedWorkout) it.id else "ride:" + (it as com.ofit.protocol.RideProgram).name }) { item ->
                if (item is com.ofit.protocol.RideProgram) { RideCard(item, Modifier.fillMaxWidth()) { onPickRide(item) }; return@gridItems }
                val saved = item as SavedWorkout
                WorkoutCard(
                    saved = saved,
                    videoId = youtubeIdFor(saved.id),
                    speedText = { units.speedText(it) },
                    onRun = { onRun(saved) },
                    onEdit = { onEdit(saved) },
                    onShare = { confirmShare = saved },
                    onDelete = { confirmDelete = saved },
                    onDuplicate = { onDuplicate(saved) },
                    favourite = saved.id in favourites,
                    onFavourite = { Favourites.toggle(listContext, saved.id) },
                )
            }
        }
    }
}

private var lastSport = "All"

/** Under this height, in dp, the header and filters scroll with the list. */
private const val SHORT_SCREEN_DP = 480

/** A ride's effort as the same Easy / Medium / Hard words the runs use. */
private fun rideLevel(r: com.ofit.protocol.RideProgram): String = LEVEL_FILTERS.getOrElse(when { r.hardestPercent < 80 -> 1; r.hardestPercent < 100 -> 2; else -> 3 }) { LEVEL_FILTERS[0] }

private val Danger = Color(0xFFF87171)
private val Muted = Color(0x99FFFFFF)
private val Ink = Color(0xFF111111)

/**
 * Tile geometry for the workout grid, shared by the run tile and the ride tile so the two come out
 * exactly the same size. A LazyVerticalGrid row is as tall as its tallest item, so equal parts are
 * what keeps the rows even.
 *
 * The numbers are also a budget. On a 1080p TV the grid viewport is ~289dp: the header and the two
 * filter rows sit outside the grid and always take ~235dp of the 540dp screen. Picture + text has
 * to come in under that, or the buttons are unreachable by remote no matter where focus scrolls.
 */
internal val TILE_PICTURE_HEIGHT = 160.dp
internal val TILE_TEXT_HEIGHT = 100.dp

@Composable
private fun WorkoutCard(
    saved: SavedWorkout,
    videoId: String?,
    speedText: (Double) -> String,
    onRun: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onDuplicate: () -> Unit = {},
    favourite: Boolean = false,
    onFavourite: () -> Unit = {},
) {
    val p = saved.program
    val accent = MaterialTheme.colorScheme.primary
    // A TV remote (issue #2): OK on the card drops focus onto Start instead of starting the run, so
    // the six controls are one press away. RIGHT is deliberately not pinned to Start — in a
    // two-column grid that made the remote jump to this tile's own button instead of walking across
    // to the tile beside it, so the grid's focus search owns it. This also retires the old reason for
    // canFocus = false — the card click no longer duplicates Start, it hands focus to it.
    val cardFocus = remember { FocusRequester() }
    val startFocus = remember { FocusRequester() }
    Card(
        // Focusable on purpose. With canFocus = false the card was not a focus stop, so Compose only
        // scrolled to the focused *button* and left the picture above the fold — the tile is taller
        // than it looks and a LazyVerticalGrid row will not keep its neighbours in view. Making the
        // card the stop (as RideCard already is) is what brings the whole tile on screen.
        modifier = Modifier.fillMaxWidth()
            .focusRequester(cardFocus)
            .clickable(onClick = { startFocus.requestFocus() }),
        shape = RoundedCornerShape(18.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(TILE_PICTURE_HEIGHT)) {
            com.ofit.app.browse.WorkoutArt(videoId, p.steps, accent, Modifier.fillMaxSize())
            Badge(formatClock(p.totalDurationSeconds), Modifier.align(Alignment.BottomEnd))
            RatingBadges(com.ofit.protocol.WorkoutRating.of(p), Modifier.align(Alignment.BottomStart).padding(10.dp))
            if (videoId != null) {
                Row(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC000000))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.label_video), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Column(Modifier.padding(10.dp).height(TILE_TEXT_HEIGHT), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val maxSpeed = p.steps.maxOfOrNull { it.speedKph } ?: 0.0
            val maxIncline = p.steps.maxOfOrNull { it.inclinePercent } ?: 0.0
            // One line, like the name above it: a long Polish summary used to wrap and make this
            // tile taller than the ones beside it.
            Text(
                pluralStringResource(
                    R.plurals.workout_list_steps_summary,
                    p.steps.size,
                    p.steps.size,
                    speedText(maxSpeed),
                    "%.0f %%".format(maxIncline),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xB3FFFFFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onRun,
                    modifier = Modifier.weight(1f).focusRequester(startFocus).focusProperties { left = cardFocus },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.start), maxLines = 1, softWrap = false)
                }
                CardIcon(
                    if (favourite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    if (favourite) "Remove ${p.name} from favourites" else "Add ${p.name} to favourites",
                    tint = if (favourite) Color(0xFFFF6B8A) else null,
                    onClick = onFavourite,
                )
                CardIcon(Icons.Filled.Edit, "Edit ${p.name}", onClick = onEdit)
                CardIcon(Icons.Filled.ContentCopy, "Duplicate ${p.name}", onClick = onDuplicate)
                CardIcon(Icons.Filled.Share, "Share ${p.name} with the community", onClick = onShare)
                CardIcon(Icons.Filled.Delete, "Delete ${p.name}", danger = true, onClick = onDelete)
            }
        }
    }
}

@Composable
private fun Badge(text: String, modifier: Modifier) {
    Text(
        text,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .padding(10.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xCC000000))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/** A square icon button for a workout card. */
@Composable
private fun CardIcon(icon: ImageVector, description: String, danger: Boolean = false, tint: Color? = null, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0x1AFFFFFF))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = description, tint = tint ?: if (danger) Danger else Color.White)
    }
}

/** One row in the Routes and rides dialog: a bold title with a blurb under it. */
@Composable
private fun RoutesMenuRow(title: String, detail: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

/**
 * The bar at the top of a screen, with a way back.
 */
@Composable
fun HeaderBar(title: String, onBack: () -> Unit, subtitle: String? = null) {
    com.ofit.app.ui.ScreenHeader(title, subtitle, onBack = onBack)
}

/** A duration as minutes and seconds. */
internal fun formatClock(seconds: Int): String {
    val minutes = seconds / 60
    val rest = seconds % 60
    return "%d:%02d".format(minutes, rest)
}
