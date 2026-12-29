package com.ofit.app.ui

import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ofit.app.browse.WorkoutArt
import com.ofit.app.data.SavedWorkout
import com.ofit.app.library.LibraryEntry
import com.ofit.app.settings.LocalUnits
import com.ofit.protocol.ConnectionState
import com.ofit.protocol.HistoryEntry
import com.ofit.protocol.HistoryTotals
import com.ofit.protocol.MachineReadiness
import com.ofit.protocol.PersonalBests
import com.ofit.protocol.TreadmillState
import com.ofit.protocol.WorkoutTemplates
import kotlinx.coroutines.delay
import java.util.Calendar
import androidx.compose.ui.res.stringResource
import com.ofit.app.R

/** Minutes a week the goal ring counts towards (the common 150-minute guideline). */
private const val WEEKLY_GOAL_MINUTES = 150

/**
 * Home: a featured-workout banner to start from, this week at a glance, and shelves of workouts to
 * pick from (the layout common to training and media apps; styled after Nuvio's design system).
 */
@Composable
fun HomeDashboard(
    state: TreadmillState,
    treadmillName: String?,
    history: List<HistoryEntry>,
    workouts: List<SavedWorkout>,
    onConnect: () -> Unit,
    onFindTreadmill: () -> Unit,
    onOpenWorkout: (SavedWorkout) -> Unit,
    onBrowse: () -> Unit,
    onMyWorkouts: () -> Unit,
    onFindVideo: () -> Unit,
    onHistory: () -> Unit,
    /** A workout to pick up again (P4): the workout and where it was. */
    resume: Pair<SavedWorkout, com.ofit.protocol.ResumePoint>? = null,
    onResume: (SavedWorkout, Long) -> Unit = { _, _ -> },
    onDismissResume: () -> Unit = {},
    /** The training plan followed (P11/P12), shown when today's session is due. */
    plan: com.ofit.protocol.TrainingPlans.Status? = null,
    onPlanStart: (com.ofit.protocol.WorkoutProgram) -> Unit = {},
    onPlans: () -> Unit = {},
    onManual: () -> Unit,
    onQuickStart: () -> Unit = {},
    youtubeIdFor: (String) -> String? = { null },
    onEdit: (SavedWorkout) -> Unit = {},
    community: List<LibraryEntry> = emptyList(),
    onLoadCommunity: () -> Unit = {},
    onTemplate: (WorkoutTemplates.Template) -> Unit = {},
    /** Play a template as it is (a 3D run with the scenery choices before Start), instead of editing it. */
    onPlayTemplate: (WorkoutTemplates.Template) -> Unit = {},
    /** Open Virtual trails with this landscape picked. */
    onTrail: (String) -> Unit = {},
) {
    LaunchedEffect(Unit) { if (community.isEmpty()) onLoadCommunity() }
    val accent = MaterialTheme.colorScheme.primary
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // 0. Pick up where you left off (P4): OpenFit closed while this workout was running.
        resume?.let { (saved, point) ->
            fun clock(ms: Long) = "%d:%02d".format(ms / 60_000, ms / 1000 % 60)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(accent.copy(alpha = 0.45f), Color(0xFF1A1A1A))))
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.pick_up_where_you_left_off), style = MaterialTheme.typography.labelMedium, color = Color(0xCCFFFFFF))
                    Text(saved.program.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(R.string.openfit_closed_at, clock(point.elapsedMillis), clock(point.totalMillis)), style = MaterialTheme.typography.bodyMedium, color = Color(0xCCFFFFFF))
                }
                androidx.compose.material3.Button(onClick = { onResume(saved, point.elapsedMillis) }) { Text(stringResource(R.string.resume)) }
                androidx.compose.material3.OutlinedButton(onClick = onDismissResume) { Text(stringResource(R.string.dismiss)) }
            }
        }

        // 0b. Today's training plan session (P11/P12).
        plan?.takeIf { it.dueToday }?.let { status ->
            val next = status.next ?: return@let
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(accent.copy(alpha = 0.45f), Color(0xFF1A1A1A))))
                    .focusProperties { canFocus = false } // TV remote: Start and Plan cover it (issue #2)
                    .clickable(onClick = onPlans)
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.todays_session, stringResource(com.ofit.app.workout.planNameRes(status.plan.id)).uppercase()), style = MaterialTheme.typography.labelMedium, color = Color(0xCCFFFFFF))
                    Text(com.ofit.app.workout.planSessionText(next.name), fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(R.string.sessions_done, next.totalDurationSeconds / 60, status.done, status.plan.totalSessions), style = MaterialTheme.typography.bodyMedium, color = Color(0xCCFFFFFF))
                }
                androidx.compose.material3.Button(onClick = { onPlanStart(next) }) { Text(stringResource(R.string.start)) }
                androidx.compose.material3.OutlinedButton(onClick = onPlans) { Text(stringResource(R.string.plan)) }
            }
        }

        // 1. Featured: the workout last run first, then others with a video.
        val last = history.firstOrNull()
        val resume = last?.let { entry -> workouts.firstOrNull { it.program.name == entry.name } }
        val featured = remember(workouts, last) {
            (listOfNotNull(resume) + workouts.sortedByDescending { youtubeIdFor(it.id) != null }.sortedByDescending { it.updatedAtMillis })
                .distinctBy { it.id }
                .take(5)
        }
        if (featured.isNotEmpty()) {
            HeroCarousel(featured, resume, last, youtubeIdFor, onOpenWorkout, onEdit)
        } else {
            EmptyHero(onFindVideo, onQuickStart)
        }

        // 2. This week at a glance.
        // Three cards of one size (user request 2026-11-24): equal widths, and as tall as the tallest.
        Row(
            Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            WeekGoalCard(history, onHistory, Modifier.weight(1f).fillMaxHeight())
            StreakCard(history, onHistory, Modifier.weight(1f).fillMaxHeight())
            TreadmillCard(state, treadmillName, onConnect, onFindTreadmill, Modifier.weight(1f).fillMaxHeight())
        }

        // 3. Shelves.
        if (workouts.isNotEmpty()) {
            Shelf(stringResource(R.string.your_workouts), onSeeAll = onMyWorkouts) {
                items(workouts.sortedByDescending { it.updatedAtMillis }, key = { it.id }) { saved ->
                    PosterCard(
                        title = saved.program.name,
                        detail = stringResource(R.string.workout_detail, lengthText(saved.program.totalDurationSeconds), saved.program.steps.size),
                        onClick = { onOpenWorkout(saved) },
                    ) { WorkoutArt(youtubeIdFor(saved.id), saved.program.steps, accent, Modifier.fillMaxSize()) }
                }
            }
        }
        if (community.isNotEmpty()) {
            Shelf(stringResource(R.string.from_the_community), onSeeAll = onBrowse) {
                items(community.take(12), key = { it.id }) { entry ->
                    PosterCard(
                        title = entry.name,
                        detail = stringResource(R.string.community_detail_min, entry.durationSeconds / 60) +
                            (if (entry.ratings > 0) stringResource(R.string.community_rating, "%.1f".format(entry.rating)) else ""),
                        onClick = onBrowse,
                    ) { WorkoutArt(entry.videoId, emptyList(), accent, Modifier.fillMaxSize()) }
                }
            }
        }
        // 3D landscapes to run through, no video needed.
        Shelf(stringResource(R.string.virtual_trails), onSeeAll = { onTrail(com.ofit.protocol.TrailProgram.TRAILS.first().key) }) {
            items(com.ofit.protocol.TrailProgram.TRAILS, key = { it.key }) { trail ->
                PosterCard(title = stringResource(com.ofit.app.workout.trailNameRes(trail.key)), detail = stringResource(com.ofit.app.workout.trailBlurbRes(trail.key)), onClick = { onTrail(trail.key) }) { TrailPicture(trail.key) }
            }
        }
        // Tap to play (3D, pick the scenery before Start); the pencil edits it instead (user 2026-11-25).
        Shelf(stringResource(R.string.start_something_new), onSeeAll = null) {
            items(WorkoutTemplates.all, key = { it.name }) { template ->
                val blank = template.name == "Blank" // nothing to play: it is for building
                PosterCard(
                    title = stringResource(com.ofit.app.workout.templateNameRes(template.name)), 
                    detail = stringResource(com.ofit.app.workout.templateDescRes(template.name)),
                    onClick = { if (blank) onTemplate(template) else onPlayTemplate(template) },
                    corner = if (blank) null else ({ focus -> EditCorner(focus) { onTemplate(template) } }),
                ) {
                    WorkoutArt(null, template.steps, accent, Modifier.fillMaxSize())
                }
            }
        }

        // 4. Everything else, as pills.
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Pill(stringResource(R.string.quick_start), Icons.Filled.Bolt, onQuickStart)
            Pill(stringResource(R.string.browse), Icons.Filled.Movie, onBrowse)
            Pill(stringResource(R.string.my_workouts), Icons.AutoMirrored.Filled.List, onMyWorkouts)
            Pill(stringResource(R.string.find_a_video), Icons.Filled.Search, onFindVideo)
            Pill(stringResource(R.string.history), Icons.Filled.History, onHistory)
            Pill(stringResource(R.string.manual_control), Icons.Filled.Tune, onManual)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun HeroCarousel(
    featured: List<SavedWorkout>,
    resume: SavedWorkout?,
    last: HistoryEntry?,
    youtubeIdFor: (String) -> String?,
    onOpen: (SavedWorkout) -> Unit,
    onEdit: (SavedWorkout) -> Unit,
) {
    val pager = rememberPagerState { featured.size }
    // A TV remote's focus inside the hero holds the carousel still, so the focused page stays.
    var focusInside by remember { mutableStateOf(false) }
    // Turns by itself every 8 s, like a featured row; a swipe takes over.
    LaunchedEffect(featured.size, focusInside) {
        while (featured.size > 1 && !focusInside) {
            delay(8_000)
            pager.animateScrollToPage((pager.currentPage + 1) % featured.size)
        }
    }
    val accent = MaterialTheme.colorScheme.primary
    val bg = MaterialTheme.colorScheme.background
    Box(
        Modifier
            .fillMaxWidth()
            .height(400.dp)
            .clip(RoundedCornerShape(28.dp))
            .onFocusChanged { focusInside = it.hasFocus },
    ) {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            val saved = featured[page]
            val p = saved.program
            // A touch on the card opens it; a TV remote skips the card and lands on Start instead.
            Box(Modifier.fillMaxSize().focusProperties { canFocus = false }.clickable { onOpen(saved) }) {
                WorkoutArt(youtubeIdFor(saved.id), p.steps, accent, Modifier.fillMaxSize(), hiRes = true)
                // Scrims: dark on the left for the text, and a fade into the page at the bottom.
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.horizontalGradient(0f to bg.copy(alpha = 0.95f), 0.55f to bg.copy(alpha = 0.35f), 1f to Color.Transparent),
                    ),
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(0.55f to Color.Transparent, 1f to bg.copy(alpha = 0.85f)),
                    ),
                )
                Column(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.56f)
                        .padding(start = 40.dp, top = 36.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    val isResume = resume?.id == saved.id && last != null
                    Text(
                        if (isResume) stringResource(R.string.start_where_you_left_off) else stringResource(R.string.featured),
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        p.name,
                        fontSize = 38.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    val units = LocalUnits.current
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Meta(Icons.Filled.Timer, lengthText(p.totalDurationSeconds))
                        Meta(Icons.Filled.Speed, stringResource(R.string.up_to, units.speedText(p.steps.maxOfOrNull { it.speedKph } ?: 0.0)))
                        Meta(Icons.AutoMirrored.Filled.TrendingUp, stringResource(R.string.percent_max, Math.round(p.steps.maxOfOrNull { it.inclinePercent } ?: 0.0).toInt()))
                        if (isResume && last != null) Meta(Icons.Filled.History, stringResource(R.string.last_run, relativeDay(last.startedAtMillis)))
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            Modifier
                                .height(52.dp)
                                .clip(RoundedCornerShape(40.dp))
                                .background(Color(0xFFF5F7F8))
                                .clickable { onOpen(saved) }
                                .padding(horizontal = 28.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFF0D0D0D))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.start), color = Color(0xFF0D0D0D), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                        Box(
                            Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(0x33FFFFFF))
                                .clickable { onEdit(saved) },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit), tint = Color.White) }
                    }
                }
            }
        }
        // Page dots.
        if (featured.size > 1) {
            Row(
                Modifier.align(Alignment.BottomEnd).padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                repeat(featured.size) { i ->
                    Box(
                        Modifier
                            .height(6.dp)
                            .width(if (i == pager.currentPage) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (i == pager.currentPage) Color.White else Color(0x66FFFFFF)),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyHero(onFindVideo: () -> Unit, onQuickStart: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background)))
            .padding(40.dp),
    ) {
        Text(stringResource(R.string.welcome), color = accent, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(stringResource(R.string.run_anywhere_in_the_world), fontSize = 38.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Pill(stringResource(R.string.find_a_running_video), Icons.Filled.Search, onFindVideo)
            Pill(stringResource(R.string.quick_start), Icons.Filled.Bolt, onQuickStart)
        }
    }
}

@Composable
private fun Meta(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color(0xCCFFFFFF), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, color = Color(0xE6FFFFFF), fontSize = 15.sp)
    }
}

/** A titled horizontal row of cards, with "See all" at the end of the title. */
@Composable
private fun Shelf(title: String, onSeeAll: (() -> Unit)?, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (onSeeAll != null) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(onClick = onSeeAll)
                        .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.see_all), fontSize = 14.sp)
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
        // 0 dp between tiles: PosterCard carries 10 dp of padding inside its clickable (for the focus
        // ring), so the pictures still sit 20 dp apart, close to the 14 dp they had before.
        LazyRow(horizontalArrangement = Arrangement.spacedBy(0.dp), contentPadding = PaddingValues(end = 16.dp), content = content)
    }
}

/**
 * A landscape poster: the picture with a subtle lit edge, then the title and a line under it.
 *
 * The padding sits inside the clickable on purpose: the focus ring (FocusRing) is drawn in the
 * outermost 6 dp of the focusable node, so without it the ring lands on the detail text below the
 * picture. Same clickable-then-padding order as Pill and the shelf's "See all".
 */
@Composable
private fun PosterCard(
    title: String,
    detail: String,
    onClick: () -> Unit,
    corner: (@Composable androidx.compose.foundation.layout.BoxScope.(Modifier) -> Unit)? = null,
    art: @Composable () -> Unit,
) {
    // A TV remote (issue #2): right from the poster reaches its corner button, and left comes back.
    val posterFocus = remember { FocusRequester() }
    val cornerFocus = remember { FocusRequester() }
    Column(
        // 320 dp so the 16 dp of padding leaves the picture the same 300 dp it had before.
        Modifier.width(320.dp)
            .focusRequester(posterFocus)
            .focusProperties { if (corner != null) right = cornerFocus }
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(14.dp))
                .border(
                    BorderStroke(1.dp, Brush.verticalGradient(listOf(Color(0x47FFFFFF), Color(0x05FFFFFF)))),
                    RoundedCornerShape(14.dp),
                ),
        ) {
            art()
            corner?.invoke(this, Modifier.focusRequester(cornerFocus).focusProperties { left = posterFocus })
        }
        Spacer(Modifier.height(8.dp))
        Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = Color(0x99FFFFFF), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Pill(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

/** This week's minutes as a ring towards the weekly goal, with the week's totals beside it. */
@Composable
private fun WeekGoalCard(history: List<HistoryEntry>, onHistory: () -> Unit, modifier: Modifier) {
    val units = LocalUnits.current
    val weekStart = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val week = HistoryTotals.of(history.filter { it.startedAtMillis >= weekStart })
    val minutes = (week.durationSeconds / 60).toInt()
    val share = (minutes / WEEKLY_GOAL_MINUTES.toFloat()).coerceIn(0f, 1f)
    val accent = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    HomeCard(modifier.clickable(onClick = onHistory)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.size(92.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = 11.dp.toPx()
                    val inset = w / 2
                    val arc = Size(size.width - w, size.height - w)
                    drawArc(track, -90f, 360f, false, Offset(inset, inset), arc, style = Stroke(w))
                    drawArc(accent, -90f, 360f * share, false, Offset(inset, inset), arc, style = Stroke(w, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$minutes", fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                    Text(stringResource(R.string.of_goal_min, WEEKLY_GOAL_MINUTES), fontSize = 11.sp, color = Color(0x99FFFFFF))
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.this_week_label), style = MaterialTheme.typography.labelMedium, color = Color(0x99FFFFFF))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Big(week.workouts.toString(), if (week.workouts == 1) stringResource(R.string.workout_lower) else stringResource(R.string.workouts_lower))
                    Big(units.distanceValueText(week.distanceMeters), units.distanceUnitLong)
                    Big("%.0f".format(week.calories), stringResource(R.string.cals))
                }
            }
        }
    }
}

@Composable
private fun StreakCard(history: List<HistoryEntry>, onHistory: () -> Unit, modifier: Modifier) {
    val bests = remember(history) { PersonalBests.of(history) }
    HomeCard(modifier.clickable(onClick = onHistory)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Color(0x33FB923C)),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFB923C), modifier = Modifier.size(36.dp)) }
            Column {
                Text(stringResource(R.string.streak), style = MaterialTheme.typography.labelMedium, color = Color(0x99FFFFFF))
                Text(
                    stringResource(R.string.week_streak, bests.weekStreak),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(stringResource(R.string.best_in_a_row, bests.bestWeekStreak), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun TreadmillCard(
    state: TreadmillState,
    name: String?,
    onConnect: () -> Unit,
    onFind: () -> Unit,
    modifier: Modifier,
) {
    val connected = state.connectionState == ConnectionState.CONNECTED
    val (title, detail) = when {
        name == null -> stringResource(R.string.no_treadmill_yet) to stringResource(R.string.find_yours_once)
        state.readiness == MachineReadiness.BUSY_LOCAL -> stringResource(R.string.in_use_by_hand) to stringResource(R.string.openfit_sends_nothing)
        connected && state.workoutMode == com.ofit.protocol.WorkoutMode.RUNNING -> stringResource(R.string.workout_running) to name
        connected -> stringResource(R.string.connected) to name
        state.connectionState == ConnectionState.CONNECTING -> stringResource(R.string.connecting) to name
        else -> stringResource(R.string.ready) to stringResource(R.string.connects_when_you_start, name)
    }
    HomeCard(modifier.clickable { if (name == null) onFind() else if (!connected) onConnect() }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (connected) Icons.Filled.BluetoothConnected else Icons.Filled.Bluetooth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.treadmill_label), style = MaterialTheme.typography.labelMedium, color = Color(0x99FFFFFF))
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(detail, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** A card in the page's style: the surface colour, 24 dp corners, a faint lit top edge. */
@Composable
private fun HomeCard(modifier: Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .border(BorderStroke(1.dp, Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x05FFFFFF)))), RoundedCornerShape(24.dp))
            .padding(20.dp),
        contentAlignment = Alignment.CenterStart,
    ) { content() }
}

@Composable
private fun Big(value: String, label: String) {
    Column {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun relativeDay(millis: Long): String {
    val days = ((System.currentTimeMillis() - millis) / 86_400_000L).toInt()
    return when (days) {
        0 -> stringResource(R.string.today)
        1 -> stringResource(R.string.yesterday)
        else -> stringResource(R.string.days_ago, days)
    }
}

/** "39 min", or "30 s" for a workout under a minute. */
@Composable
private fun lengthText(seconds: Int): String =
    if (seconds < 60) stringResource(R.string.seconds_short, seconds)
    else stringResource(R.string.minutes_short, seconds / 60)

/** A small pencil in the corner of a poster: edit instead of play. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.EditCorner(focus: Modifier, onClick: () -> Unit) {
    Box(
        Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp)
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xAA0D0D0D))
            .then(focus)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(androidx.compose.material.icons.Icons.Filled.Edit, contentDescription = stringResource(R.string.edit), tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

/** A virtual trail's picture (assets/world/preview/<key>.jpg), or a plain colour if it is missing. */
@Composable
private fun TrailPicture(key: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val picture = remember(key) {
        runCatching { context.assets.open("world/preview/$key.jpg").use { android.graphics.BitmapFactory.decodeStream(it) }?.asImageBitmap() }.getOrNull()
    }
    if (picture != null) {
        androidx.compose.foundation.Image(picture, contentDescription = null, contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize())
    } else {
        Box(Modifier.fillMaxSize().background(Color(0xFF2E7D6B)))
    }
}
