package com.ofit.app.workout
import androidx.compose.ui.res.stringResource
import com.ofit.app.R

import com.ofit.app.ui.theme.remoteTextField
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ofit.protocol.PowerZones
import com.ofit.protocol.RideProgram
import com.ofit.protocol.RideWorkouts

/**
 * The cycling workouts (cyclist support, 2026-11-26): pick one and ride it on the simulated bike. Laid out exactly like My workouts
 * (user 2026-11-26: "it jumps around to different menu experiences"): the same header with action buttons and the Run | Ride switch at the
 * right, then search and sort, filter chips, and a grid of cards.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RidesScreen(ftpWatts: Int?, onPick: (RideProgram) -> Unit, onBack: () -> Unit, onVirtual: () -> Unit = {}, onVideos: () -> Unit = {},
    /** Cross over to My workouts, and open the bike simulator. */
    onRun: (() -> Unit)? = null, onSimulator: (() -> Unit)? = null) {
    // Stable keys, not display labels: the chips are translated, but the filter state must not change
    // with the language, and the search below still matches the protocol's canonical workout name.
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf("name") }
    var filter by remember { mutableStateOf("all") }
    var levelFilter by remember { mutableStateOf("any") }
    val accent = MaterialTheme.colorScheme.primary
    val all = RideWorkouts.all
    // The titles the rider actually sees, so search and sort follow the language rather than the
    // protocol's canonical English name.
    val titles = all.associateWith { RideLabels.programTitle(it) }
    val shown = all
        .filter { query.isBlank() || (titles[it] ?: it.name).contains(query.trim(), ignoreCase = true) }
        .filter {
            when (filter) {
                "under40" -> it.totalDurationSeconds < 40 * 60
                "40plus" -> it.totalDurationSeconds >= 40 * 60
                else -> true
            }
        }
        .filter {
            when (levelFilter) {
                "easy" -> it.hardestPercent < 80
                "medium" -> it.hardestPercent in 80..99
                "hard" -> it.hardestPercent >= 100
                else -> true
            }
        }
        .let { list ->
            when (sort) {
                "shortest" -> list.sortedBy { it.totalDurationSeconds }
                "longest" -> list.sortedByDescending { it.totalDurationSeconds }
                "hardest" -> list.sortedByDescending { it.hardestPercent }
                else -> list.sortedBy { (titles[it] ?: it.name).lowercase() }
            }
        }
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        com.ofit.app.ui.ScreenHeader(
            stringResource(R.string.rides_title),
            stringResource(
                if (ftpWatts != null) R.string.rides_subtitle_with_ftp else R.string.rides_subtitle_no_ftp,
                all.size,
                ftpWatts ?: 200,
            ),
            onBack = onBack,
        ) {
            Button(onClick = onVirtual) {
                Icon(Icons.Filled.Terrain, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.label_virtual_routes))
            }
            OutlinedButton(onClick = onVideos) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.label_video_rides))
            }
            onSimulator?.let {
                OutlinedButton(onClick = it) {
                    Icon(Icons.AutoMirrored.Filled.DirectionsBike, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.label_simulator))
                }
            }
            onRun?.let { Spacer(Modifier.width(10.dp)); RunRideSwitch(true, it, {}) }
        }
        // A FlowRow, not a Row: the search box, three filter chips and four sort pills together are
        // wider than a phone or a TV viewport, and in a single Row the sort pills were pushed off
        // the right-hand edge and could not be reached with a remote.
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.ride_search)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.widthIn(min = 200.dp, max = 260.dp).remoteTextField(),
            )
            listOf(
                "all" to R.string.filter_all,
                "under40" to R.string.rides_filter_under_40_min,
                "40plus" to R.string.filter_40_min_plus,
            ).forEach { (key, labelRes) ->
                FilterChip(selected = filter == key, onClick = { filter = key }, label = { Text(stringResource(labelRes)) })
            }
            listOf(
                "name" to R.string.sort_name,
                "shortest" to R.string.sort_shortest,
                "longest" to R.string.sort_longest,
                "hardest" to R.string.rides_sort_hardest,
            ).forEach { (key, labelRes) ->
                val on = key == sort
                Text(
                    stringResource(labelRes),
                    maxLines = 1,
                    softWrap = false,
                    color = if (on) Color(0xFF111111) else Color.White,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (on) accent else Color(0x1AFFFFFF))
                        .clickable { sort = key }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                "any" to R.string.filter_any_effort,
                "easy" to R.string.filter_easy,
                "medium" to R.string.filter_medium,
                "hard" to R.string.filter_hard,
            ).forEach { (key, labelRes) ->
                FilterChip(selected = levelFilter == key, onClick = { levelFilter = key }, label = { Text(stringResource(labelRes)) })
            }
        }
        if (shown.isEmpty()) {
            Text(
                if (query.isBlank()) stringResource(R.string.rides_no_match_filters)
                else stringResource(R.string.nothing_matches_query, query.trim()),
                style = MaterialTheme.typography.bodyLarge,
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(shown, key = { it.name }) { w -> RideCard(w, Modifier.fillMaxWidth()) { onPick(w) } }
            }
        }
    }
}

@Composable
internal fun RideCard(w: RideProgram, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(Color(0xFF16181D)).border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp)).clickable(onClick = onClick),
    ) {
        // Same picture height and same text block as the run tile, so the two tiles are the same size.
        RideShape(w, Modifier.fillMaxWidth().height(TILE_PICTURE_HEIGHT))
        Column(Modifier.padding(10.dp).height(TILE_TEXT_HEIGHT), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(RideLabels.programTitle(w), fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
            Text(stringResource(R.string.hardest_ftp_percent, w.hardestPercent), fontSize = 12.sp, color = Color(0xAAFFFFFF))
            // weight, not a fixed height: the blurb takes whatever the shared block leaves.
            Text(RideLabels.programDescription(w), fontSize = 12.sp, color = Color(0x99FFFFFF), maxLines = 3, lineHeight = 15.sp, modifier = Modifier.weight(1f))
        }
    }
}

/** A workout's shape: one bar per step, as tall as its power and as wide as its time, coloured by zone. */
@Composable
fun RideShape(program: RideProgram, modifier: Modifier) {
    val zoneOf = PowerZones(100) // a share of FTP is the same as watts at an FTP of 100
    Canvas(modifier.background(Color(0xFF0E1014))) {
        val total = program.totalDurationSeconds.toFloat().coerceAtLeast(1f)
        val top = (program.hardestPercent.coerceAtLeast(100) + 10).toFloat()
        var x = 0f
        for (s in program.steps) {
            val w = size.width * s.durationSeconds / total
            val h = size.height * s.powerPercentFtp / top
            val c = POWER_ZONE_COLOURS[zoneOf.zoneOf(s.powerPercentFtp) - 1]
            drawRect(c.copy(alpha = 0.9f), Offset(x, size.height - h), Size(w + 0.6f, h))
            x += w
        }
    }
}
