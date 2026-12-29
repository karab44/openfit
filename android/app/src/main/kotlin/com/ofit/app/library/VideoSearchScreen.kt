package com.ofit.app.library

import com.ofit.app.ui.theme.remoteTextField
import androidx.compose.material.icons.filled.PlayArrow

import androidx.compose.foundation.layout.aspectRatio

import androidx.compose.foundation.clickable

import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ofit.app.settings.LocalUnits
import androidx.compose.ui.res.stringResource
import com.ofit.app.R
import com.ofit.app.workout.HeaderBar
import com.ofit.app.workout.formatClock
import com.ofit.protocol.WorkoutProgram

/**
 * Search YouTube for a running video and turn it into a workout.
 *
 * Nothing is downloaded. The server asks a video model to watch the public video, and the answer
 * comes back as a list of steps. The video plays in YouTube's own player when the workout runs.
 */
@Composable
fun VideoSearchScreen(
    results: List<VideoHit>,
    searching: Boolean,
    error: String?,
    analysis: AnalysisState,
    onSearch: (String) -> Unit,
    onMakeWorkout: (VideoHit) -> Unit,
    onKeep: (AnalysisState.Done, Boolean) -> Unit,
    onDiscard: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialQuery: String = "",
    hasOwnKey: Boolean = false,
    onAddKey: () -> Unit = {},
    onMakeManual: (VideoHit) -> Unit = {},
) {
    var query by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
    // The video being previewed in the popup, if any.
    var previewing by androidx.compose.runtime.remember { mutableStateOf<VideoHit?>(null) }
    previewing?.let { video ->
        VideoPreviewDialog(
            video = video,
            onClose = { previewing = null },
            onMakeWorkout = { previewing = null; onMakeWorkout(video) },
            onMakeManual = { previewing = null; onMakeManual(video) },
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
    ) {
        HeaderBar(title = stringResource(R.string.find_a_running_video), onBack = onBack, subtitle = stringResource(R.string.video_search_subtitle))
        // Bring your own key: where people need it, a one-tap way to set it up.
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Text(
                if (hasOwnKey) stringResource(R.string.video_key_banner_own)
                else stringResource(R.string.video_key_banner_no_key),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            androidx.compose.material3.TextButton(onClick = onAddKey) {
                Text(if (hasOwnKey) stringResource(R.string.video_key_manage) else stringResource(R.string.video_key_get_free))
            }
        }
        Spacer(Modifier.height(8.dp))

        when (analysis) {
            AnalysisState.Idle -> Unit
            is AnalysisState.Working -> {
                WorkingCard(analysis.video)
                return@Column
            }
            is AnalysisState.Done -> {
                DoneCard(analysis, onKeep, onDiscard)
                return@Column
            }
            is AnalysisState.Failed -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(stringResource(R.string.workout_list_could_not_make), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(analysis.reason, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onDiscard) { Text(stringResource(R.string.video_search_back_to_results)) }
                    }
                }
                return@Column
            }
        }

        // The search, as a lit panel in Home's style (Lane 1b "exciting screen" pass).
        val accent = MaterialTheme.colorScheme.primary
        Row(
            Modifier
                .fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(accent.copy(alpha = 0.35f), androidx.compose.ui.graphics.Color(0xFF1A1A1F))))
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.browse_where_run)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                modifier = Modifier.weight(1f).remoteTextField(),
            )
            Button(
                onClick = { onSearch(query) },
                enabled = query.trim().length >= 2 && !searching,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.White, contentColor = androidx.compose.ui.graphics.Color.Black),
                modifier = Modifier.height(56.dp),
            ) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_search), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))

        if (searching) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text(stringResource(R.string.video_search_looking), style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (error != null) {
            Text(error, style = MaterialTheme.typography.bodyMedium)
        }
        if (results.isEmpty() && !searching && error == null) {
            SearchIdeas(onPick = { place -> query = place; onSearch(place) })
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results, key = { it.id }) { video ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    androidx.compose.foundation.layout.Row(
                        Modifier.padding(12.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        com.ofit.app.browse.WorkoutArt(
                            videoId = video.id,
                            steps = emptyList(),
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .width(213.dp)
                                .height(120.dp)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                                .clickable { previewing = video },
                        )
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(video.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 2)
                            Text(
                                "${video.channel}  ·  ${formatClock(video.durationSeconds)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Spacer(Modifier.height(8.dp))
                            val tooShortOrLong = video.durationSeconds < 120 || video.durationSeconds > 3600
                            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onMakeWorkout(video) }, enabled = !tooShortOrLong) {
                                    Text(stringResource(if (tooShortOrLong) R.string.video_needs_2_to_60 else R.string.video_make_workout_ai))
                                }
                                // No AI: author it by hand on the timeline while the video plays.
                                androidx.compose.material3.OutlinedButton(onClick = { onMakeManual(video) }) {
                                    Text(stringResource(R.string.series_make_myself))
                                }
                                androidx.compose.material3.OutlinedButton(onClick = { previewing = video }) {
                                    Icon(androidx.compose.material.icons.Icons.Filled.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.workout_list_preview))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkingCard(video: VideoHit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // There is no progress report from the server, so this is an estimate from the video's
            // length (about a minute for 40 minutes of video); it waits at 95 % until the answer comes.
            val expectedMillis = (video.durationSeconds * 1500L / 60).coerceIn(20_000L, 180_000L)
            var elapsed by androidx.compose.runtime.remember { mutableStateOf(0L) }
            androidx.compose.runtime.LaunchedEffect(video.id) {
                val start = System.currentTimeMillis()
                while (true) {
                    elapsed = System.currentTimeMillis() - start
                    kotlinx.coroutines.delay(250)
                }
            }
            val share = com.ofit.protocol.AnalysisProgress.estimate(elapsed, expectedMillis)
            Text(stringResource(R.string.workout_list_making), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(video.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.LinearProgressIndicator(
                    progress = { share },
                    modifier = Modifier.weight(1f).height(10.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(5.dp)),
                )
                Spacer(Modifier.width(14.dp))
                Text("${(share * 100).toInt()} %", fontWeight = FontWeight.Bold)
            }
            Text(
                com.ofit.protocol.AnalysisProgress.stage(share) + " · about ${expectedMillis / 1000} s in all (estimated)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "A video model works out the speed and slope of each half minute. Keep this screen open.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun DoneCard(done: AnalysisState.Done, onKeep: (AnalysisState.Done, Boolean) -> Unit, onDiscard: () -> Unit) {
    val units = LocalUnits.current
    val program: WorkoutProgram = done.analysis.program
    val speeds = program.steps.map { it.speedKph }
    val inclines = program.steps.map { it.inclinePercent }
    var share by remember { mutableStateOf(false) }
    // Preview the video before saving (user request 2026-11-24), from where the run starts.
    var previewing by remember { mutableStateOf(false) }
    val runStart = program.introEndSeconds ?: 0

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (previewing) {
                val openedAt = remember { System.currentTimeMillis() }
                androidx.compose.foundation.layout.Box(
                    Modifier
                        .fillMaxWidth(0.7f)
                        .aspectRatio(16f / 9f)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
                        .background(androidx.compose.ui.graphics.Color.Black),
                ) {
                    com.ofit.app.workout.YouTubePlayer(
                        videoId = done.analysis.videoId,
                        playing = true,
                        positionMillis = { runStart * 1000 + (System.currentTimeMillis() - openedAt).toInt() },
                        seekRequest = 1,
                        volume = 60,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Text(program.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2)
            Text(stringResource(R.string.steps_count_format, program.steps.size, formatClock(program.totalDurationSeconds)), style = MaterialTheme.typography.bodyMedium)
            Text(
                "Speed ${units.speedFromKph(speeds.min()).fmt()} to ${units.speedText(speeds.max())}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Incline ${inclines.min().fmt()} to ${inclines.max().fmt()} %",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (program.introEndSeconds != null || program.outroStartSeconds != null) {
                Text(
                    listOfNotNull(
                        program.introEndSeconds?.let { "Intro until ${formatClock(it)}" },
                        program.outroStartSeconds?.let { "outro from ${formatClock(it)}" },
                    ).joinToString(", ") + ": skipped when it runs (change it in the editor).",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                "These numbers are estimates made by a video model, not measurements " +
                    "(its own confidence: ${(done.analysis.confidence * 100).toInt()} %). " +
                    "Check the first minutes against how it feels, and edit any step you like.",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Checkbox(checked = share, onCheckedChange = { share = it })
                Text(stringResource(R.string.workout_list_share_community), style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onKeep(done, share) }) { Text(stringResource(R.string.workout_list_save_workout)) }
                OutlinedButton(onClick = { previewing = !previewing }) { Text(stringResource(if (previewing) R.string.hide_preview else R.string.preview_video)) }
                OutlinedButton(onClick = onDiscard) { Text(stringResource(R.string.workout_list_discard)) }
            }
        }
    }
}

private fun Double.fmt() = "%.1f".format(java.util.Locale.ROOT, this)

/** A preview of a search result: the video playing, its details, and the two ways to make a workout. */
@Composable
private fun VideoPreviewDialog(video: VideoHit, onClose: () -> Unit, onMakeWorkout: () -> Unit, onMakeManual: () -> Unit) {
    // Start a quarter of the way in, where the scenery usually is, and let it play from there.
    val startMillis = (video.durationSeconds * 1000L / 4).toInt()
    val openedAt = androidx.compose.runtime.remember { System.currentTimeMillis() }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onClose,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.75f)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.foundation.layout.Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .background(androidx.compose.ui.graphics.Color.Black),
            ) {
                com.ofit.app.workout.YouTubePlayer(
                    videoId = video.id,
                    playing = true,
                    positionMillis = { startMillis + (System.currentTimeMillis() - openedAt).toInt() },
                    seekRequest = 1,
                    volume = 60,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Text(video.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 2)
            Text("${video.channel}  ·  ${formatClock(video.durationSeconds)}", style = MaterialTheme.typography.bodyMedium)
            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val tooShortOrLong = video.durationSeconds < 120 || video.durationSeconds > 3600
                Button(onClick = onMakeWorkout, enabled = !tooShortOrLong) {
                    Text(stringResource(if (tooShortOrLong) R.string.video_needs_2_to_60 else R.string.video_make_workout_ai))
                }
                OutlinedButton(onClick = onMakeManual) { Text(stringResource(R.string.series_make_myself)) }
                Spacer(Modifier.weight(1f))
                androidx.compose.material3.TextButton(onClick = onClose) { Text(stringResource(R.string.action_close)) }
            }
        }
    }
}

/** Places to try, as colour tiles: one tap searches. */
private val IDEAS = listOf(
    Triple(R.string.idea_swiss_alps, R.string.idea_swiss_alps_desc, listOf(0xFF1E6091, 0xFF52B69A)),
    Triple(R.string.idea_tokyo, R.string.idea_tokyo_desc, listOf(0xFF7B2CBF, 0xFFE0AAFF)),
    Triple(R.string.idea_paris, R.string.idea_paris_desc, listOf(0xFF3A0CA3, 0xFF4CC9F0)),
    Triple(R.string.idea_beach_run, R.string.idea_beach_run_desc, listOf(0xFFF77F00, 0xFFFCBF49)),
    Triple(R.string.idea_forest_trail, R.string.idea_forest_trail_desc, listOf(0xFF2D6A4F, 0xFF95D5B2)),
    Triple(R.string.idea_snowy_trail, R.string.idea_snowy_trail_desc, listOf(0xFF457B9D, 0xFFE0FBFC)),
    Triple(R.string.idea_new_york, R.string.idea_new_york_desc, listOf(0xFFD00000, 0xFFFFBA08)),
    Triple(R.string.idea_coastal_path, R.string.idea_coastal_path_desc, listOf(0xFF006D77, 0xFF83C5BE)),
)

@Composable
private fun SearchIdeas(onPick: (String) -> Unit) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(androidx.compose.foundation.rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.quick_start_where_today), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        IDEAS.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { (placeRes, detailRes, colors) ->
                    val placeText = stringResource(placeRes)
                    val detailText = stringResource(detailRes)
                    Column(
                        Modifier
                            .weight(1f)
                            .height(120.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                            .background(androidx.compose.ui.graphics.Brush.linearGradient(colors.map { androidx.compose.ui.graphics.Color(it) }))
                            .clickable { onPick(placeText) }
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        Text(placeText, color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Text(detailText, color = androidx.compose.ui.graphics.Color(0xE6FFFFFF), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Text(stringResource(R.string.misc_how_it_works), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf(
                Triple("1", stringResource(R.string.video_step_find_title), stringResource(R.string.video_step_find_desc)),
                Triple("2", stringResource(R.string.video_step_ai_title), stringResource(R.string.video_step_ai_desc)),
                Triple("3", stringResource(R.string.video_step_run_title), stringResource(R.string.video_step_run_desc)),
            ).forEach { (n, title, text) ->
                Row(
                    Modifier
                        .weight(1f)
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.size(44.dp).clip(androidx.compose.foundation.shape.CircleShape).background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) { Text(n, color = androidx.compose.ui.graphics.Color.Black, fontWeight = FontWeight.Bold) }
                    Column {
                        Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(text, style = MaterialTheme.typography.bodyMedium, color = androidx.compose.ui.graphics.Color(0xB3FFFFFF))
                    }
                }
            }
        }
        Text(stringResource(R.string.video_search_only_playable), style = MaterialTheme.typography.bodySmall, color = androidx.compose.ui.graphics.Color(0x99FFFFFF))
    }
}
