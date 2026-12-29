package com.ofit.app.library
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.ofit.app.R

import com.ofit.app.ui.theme.remoteTextField
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ofit.app.browse.WorkoutArt
import com.ofit.app.workout.HeaderBar
import com.ofit.app.workout.TILE_PICTURE_HEIGHT
import com.ofit.app.workout.TILE_TEXT_HEIGHT
import com.ofit.app.workout.formatClock
import com.ofit.app.workout.matches
import java.util.Locale

/** What the Community list can be narrowed to (besides the search box). */
enum class CommunityFilter(val label: String) {
    ALL("All"),
    VIDEO("With video"),
    SHORT("Under 20 min"),
    LONG("40 min +"),
    FROM_VIDEO("Made from a video"),
}

/** Search and filter the community list; pure, so it is easy to reason about. */
fun filterCommunity(
    entries: List<LibraryEntry>,
    query: String,
    filter: CommunityFilter,
    level: String = com.ofit.app.workout.LEVEL_FILTERS[0],
    kind: String = com.ofit.app.workout.KIND_FILTERS[0],
): List<LibraryEntry> {
    val q = query.trim()
    return entries
        .filter { q.isEmpty() || it.name.contains(q, ignoreCase = true) }
        .filter {
            when (filter) {
                CommunityFilter.ALL -> true
                CommunityFilter.VIDEO -> it.videoId != null
                CommunityFilter.SHORT -> it.durationSeconds < 20 * 60
                CommunityFilter.LONG -> it.durationSeconds >= 40 * 60
                CommunityFilter.FROM_VIDEO -> it.origin == "analysis"
            }
        }
        .filter { it.effort.matches(level, kind) }
}

/**
 * The community library: workouts other people made and shared, as the same picture grid as
 * My workouts, with search and filters. A workout here is only its steps and a YouTube video id;
 * saving one puts the steps on this tablet.
 */
@Composable
fun LibraryScreen(
    entries: List<LibraryEntry>,
    loading: Boolean,
    error: String?,
    onLoad: (top: Boolean) -> Unit,
    onSave: (LibraryEntry) -> Unit,
    onRate: (LibraryEntry, Int) -> Unit,
    onBack: () -> Unit,
    /** Report a workout to moderation, with one of the server's reasons. */
    onReport: (LibraryEntry, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    /** Names already in My workouts, to mark those as saved. */
    savedNames: Set<String> = emptySet(),
    /** Start a workout that is already in My workouts (user request 2026-11-24). */
    onPlay: (LibraryEntry) -> Unit = {},
    /** The owner can remove a workout from the library at once; null for everyone else. */
    onRemove: ((LibraryEntry) -> Unit)? = null,
) {
    var top by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(CommunityFilter.ALL) }
    var levelFilter by rememberSaveable { mutableStateOf(com.ofit.app.workout.LEVEL_FILTERS[0]) }
    var kindFilter by rememberSaveable { mutableStateOf(com.ofit.app.workout.KIND_FILTERS[0]) }
    LaunchedEffect(top) { onLoad(top) }
    val shown = remember(entries, query, filter, levelFilter, kindFilter) { filterCommunity(entries, query, filter, levelFilter, kindFilter) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HeaderBar(
            title = stringResource(R.string.library_title),
            onBack = onBack,
            subtitle = pluralStringResource(R.plurals.library_shared_count, entries.size, entries.size),
        )
        // Search, community filters, the sort label and the sort chips: one row that scrolls
        // sideways rather than wrapping, the same as the Treningi screen. Together they are far
        // wider than a phone or a TV viewport, so a FlowRow pushed "Najlepiej oceniane" onto a line
        // of its own. A scrollable Row keeps every chip composed and brings the focused one into
        // view, so a TV remote still reaches them all.
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.browse_search_community)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.widthIn(min = 200.dp, max = 320.dp).remoteTextField(),
            )
            CommunityFilter.entries.forEach { option ->
                FilterChip(selected = filter == option, onClick = { filter = option }, label = { Text(stringResource(com.ofit.app.workout.communityFilterLabelRes(option.label))) })
            }
            Text(stringResource(R.string.action_sort), style = MaterialTheme.typography.labelLarge)
            FilterChip(selected = !top, onClick = { top = false }, label = { Text(stringResource(R.string.workout_list_newest)) })
            FilterChip(selected = top, onClick = { top = true }, label = { Text(stringResource(R.string.workout_list_top_rated)) })
        }
        // Effort and type: the same one scrollable row, so "Bieg" and "Bieg-spacer" stay beside
        // "Spacer" instead of falling onto a line of their own.
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            com.ofit.app.workout.LEVEL_FILTERS.forEach { option ->
                FilterChip(selected = levelFilter == option, onClick = { levelFilter = option }, label = { Text(stringResource(com.ofit.app.workout.levelFilterLabelRes(option))) })
            }
            Spacer(Modifier.width(14.dp))
            com.ofit.app.workout.KIND_FILTERS.forEach { option ->
                FilterChip(selected = kindFilter == option, onClick = { kindFilter = option }, label = { Text(stringResource(com.ofit.app.workout.kindFilterLabelRes(option))) })
            }
        }

        if (loading && entries.isEmpty()) CircularProgressIndicator()
        if (error != null) Text(error, style = MaterialTheme.typography.bodyMedium)
        if (!loading && error == null && entries.isEmpty()) {
            Text(
                stringResource(R.string.library_empty),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (entries.isNotEmpty() && shown.isEmpty()) {
            Text(stringResource(R.string.browse_no_community_match), color = Color(0x99FFFFFF))
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 340.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(shown, key = { it.id }) { entry ->
                CommunityGridCard(
                    entry,
                    saved = entry.name in savedNames,
                    onSave = { onSave(entry) },
                    onRate = { onRate(entry, it) },
                    onReport = { onReport(entry, it) },
                    onPlay = { onPlay(entry) },
                    onRemove = onRemove?.let { remove -> { remove(entry) } },
                )
            }
        }
    }
}

@Composable
private fun CommunityGridCard(
    entry: LibraryEntry,
    saved: Boolean,
    onSave: () -> Unit,
    onRate: (Int) -> Unit,
    onReport: (String) -> Unit = {},
    onPlay: () -> Unit = {},
    onRemove: (() -> Unit)? = null,
) {
    var tapped by remember { mutableStateOf(false) }
    var reporting by remember { mutableStateOf(false) }
    if (reporting) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { reporting = false },
            title = { Text(stringResource(R.string.library_report, entry.name)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.series_report_reason), color = Color(0xB3FFFFFF))
                    REPORT_REASONS.forEach { (id, labelRes) ->
                        Text(
                            stringResource(labelRes),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x14FFFFFF))
                                .clickable { reporting = false; onReport(id) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                Row {
                    // The owner: take it out at once, no reports needed.
                    if (onRemove != null) {
                        androidx.compose.material3.TextButton(onClick = { reporting = false; onRemove() }) { Text(stringResource(R.string.owner_token_remove_now)) }
                    }
                    androidx.compose.material3.TextButton(onClick = { reporting = false }) { Text(stringResource(R.string.action_cancel)) }
                }
            },
        )
    }
    val isSaved = saved || tapped
    val accent = MaterialTheme.colorScheme.primary
    // A TV remote, the same wiring the run tile uses (WorkoutListScreen): OK on the card drops focus
    // onto Save instead of saving, so the pill and the five stars are one press away. RIGHT is
    // deliberately not pinned to Save — in a two-column grid that made the remote jump to this tile's
    // own pill instead of walking across to the tile beside it, so the grid's focus search owns it.
    val cardFocus = remember { FocusRequester() }
    val saveFocus = remember { FocusRequester() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(cardFocus)
            .clickable(onClick = { saveFocus.requestFocus() }),
        shape = RoundedCornerShape(18.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                // Fixed height, not aspectRatio(16/9): at the grid's 340dp minimum a 16:9 picture is
                // 191dp tall and the whole tile came to ~317dp against a ~289dp viewport, which pushed
                // the description and the Save row off the bottom. See TILE_PICTURE_HEIGHT.
                .height(TILE_PICTURE_HEIGHT)
                .border(BorderStroke(1.dp, Brush.verticalGradient(listOf(Color(0x47FFFFFF), Color(0x05FFFFFF)))), RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)),
        ) {
            WorkoutArt(entry.videoId, emptyList(), accent, Modifier.fillMaxSize())
            Badge(formatClock(entry.durationSeconds), Modifier.align(Alignment.BottomEnd))
            // Report (moderation): a small flag in the corner.
            Icon(
                Icons.Filled.Flag,
                contentDescription = stringResource(R.string.cd_report, entry.name),
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0x99000000))
                    .clickable { reporting = true }
                    .padding(10.dp),
            )
            entry.effort?.let { com.ofit.app.workout.RatingBadges(it, Modifier.align(Alignment.BottomStart).padding(10.dp)) }
            if (entry.ratings > 0) {
                Row(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC000000))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFC857), modifier = Modifier.size(16.dp))
                    Text(" %.1f".format(Locale.ROOT, entry.rating), color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        // The same fixed block as the run tile, so both grids keep even rows and the tile stays under
        // the ~289dp the header and the two filter rows leave.
        Column(Modifier.padding(10.dp).height(TILE_TEXT_HEIGHT), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(entry.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            // One line, like the name above it: a long description used to wrap and push the Save row
            // off the bottom of the tile.
            Text(
                "${entry.steps} steps" + (if (entry.origin == "analysis") " · made from a video" else ""),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xB3FFFFFF),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Save: a wide pill, then the stars to rate it.
                // Saved already: Play starts it from My workouts (user request 2026-11-24).
                Row(
                    Modifier
                        .height(44.dp)
                        .focusRequester(saveFocus)
                        .focusProperties { left = cardFocus }
                        .clip(RoundedCornerShape(22.dp))
                        .background(accent)
                        .clickable { if (isSaved) onPlay() else { tapped = true; onSave() } }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(if (isSaved) Icons.Filled.PlayArrow else Icons.Filled.Add, contentDescription = null, tint = Color(0xFF111111))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isSaved) stringResource(R.string.library_play) else stringResource(R.string.action_save), color = Color(0xFF111111), fontWeight = FontWeight.SemiBold)
                }
                if (isSaved) {
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.cd_in_your_workouts), tint = Color(0xFF4ADE80), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.weight(1f))
                for (star in 1..5) {
                    Icon(
                        if (star <= Math.round(entry.rating).toInt() && entry.ratings > 0) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = stringResource(R.string.cd_rate_star, star),
                        tint = Color(0xFFFFC857),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onRate(star) }
                            .padding(3.dp),
                    )
                }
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
        fontSize = 14.sp,
        modifier = modifier
            .padding(10.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xCC000000))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}


/**
 * The reasons the server accepts (backend/lib/moderation.ts). The id is what goes back to the
 * server, so it stays the protocol's English one; only the label the runner sees is localized.
 */
private val REPORT_REASONS = listOf(
    "adult" to R.string.library_report_adult,
    "violent" to R.string.library_report_violent,
    "hateful" to R.string.library_report_hateful,
    "illegal" to R.string.library_report_illegal,
    "spam" to R.string.library_report_spam,
    "broken" to R.string.library_report_broken,
    "other" to R.string.library_report_other,
)
