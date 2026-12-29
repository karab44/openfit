package com.ofit.app.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ofit.protocol.WorkoutRating

/** The colour of an effort level: green, amber, red. */
fun levelColor(level: WorkoutRating.Level): Color = when (level) {
    WorkoutRating.Level.EASY -> Color(0xFF34D399)
    WorkoutRating.Level.MEDIUM -> Color(0xFFFBBF24)
    WorkoutRating.Level.HARD -> Color(0xFFF87171)
}

/** Two small tags for a workout card: its effort ("Medium", coloured) and its type ("Run"). */
@Composable
fun RatingBadges(rating: WorkoutRating.Rating, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        val c = levelColor(rating.level)
        Text(
            stringResource(levelFilterLabelRes(rating.level.label)),
            color = c,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xCC000000)).padding(horizontal = 8.dp, vertical = 3.dp),
        )
        Text(
            stringResource(kindFilterLabelRes(rating.kind.label)),
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xCC000000)).padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/** The effort and type filters shared by the workout lists: "Any" or one value. */
val LEVEL_FILTERS = listOf("Any effort") + WorkoutRating.Level.entries.map { it.label }
val KIND_FILTERS = listOf("Any type") + WorkoutRating.Kind.entries.map { it.label }

/** Map English filter labels to string resource IDs for localization. */
fun levelFilterLabelRes(label: String): Int = when (label) {
    "Any effort" -> com.ofit.app.R.string.filter_any_effort
    "Easy" -> com.ofit.app.R.string.filter_easy
    "Medium" -> com.ofit.app.R.string.filter_medium
    "Hard" -> com.ofit.app.R.string.filter_hard
    else -> com.ofit.app.R.string.filter_any_effort
}

fun kindFilterLabelRes(label: String): Int = when (label) {
    "Any type" -> com.ofit.app.R.string.filter_any_type
    "Walk" -> com.ofit.app.R.string.filter_walk
    "Run" -> com.ofit.app.R.string.filter_run
    "Run-walk" -> com.ofit.app.R.string.filter_run_walk
    else -> com.ofit.app.R.string.filter_any_type
}

/** Map History filter labels to string resource IDs for localization. */
fun historyShowFilterLabelRes(label: String): Int = when (label) {
    "All" -> com.ofit.app.R.string.filter_all
    "Treadmill" -> com.ofit.app.R.string.filter_treadmill
    "No treadmill" -> com.ofit.app.R.string.filter_no_treadmill
    "Completed" -> com.ofit.app.R.string.filter_completed
    "Last 30 days" -> com.ofit.app.R.string.filter_last_30_days
    else -> com.ofit.app.R.string.filter_all
}

fun historySortFilterLabelRes(label: String): Int = when (label) {
    "Newest" -> com.ofit.app.R.string.workout_list_newest
    "Longest" -> com.ofit.app.R.string.filter_longest
    "Farthest" -> com.ofit.app.R.string.filter_farthest
    "Calories" -> com.ofit.app.R.string.filter_calories
    else -> com.ofit.app.R.string.workout_list_newest
}

/** Map Community filter labels to string resource IDs for localization. */
fun communityFilterLabelRes(label: String): Int = when (label) {
    "All" -> com.ofit.app.R.string.filter_all
    "With video" -> com.ofit.app.R.string.filter_with_video
    "Under 20 min" -> com.ofit.app.R.string.filter_under_20_min
    "40 min +" -> com.ofit.app.R.string.filter_40_min_plus
    "Made from a video" -> com.ofit.app.R.string.filter_made_from_video
    else -> com.ofit.app.R.string.filter_all
}

/** Map Intensity level labels to string resource IDs for localization. */
fun intensityLabelRes(label: String): Int = when (label) {
    "Gentle" -> com.ofit.app.R.string.intensity_gentle
    "Easy" -> com.ofit.app.R.string.intensity_easy
    "Standard" -> com.ofit.app.R.string.intensity_standard
    "Hard" -> com.ofit.app.R.string.intensity_hard
    "Hardest" -> com.ofit.app.R.string.intensity_hardest
    else -> com.ofit.app.R.string.intensity_standard
}

/** Map Series.Kind labels to string resource IDs for localization. */
fun seriesKindLabelRes(kind: com.ofit.protocol.Series.Kind): Int = when (kind) {
    com.ofit.protocol.Series.Kind.WALKING -> com.ofit.app.R.string.series_kind_walking
    com.ofit.protocol.Series.Kind.WALK_TO_RUN -> com.ofit.app.R.string.series_kind_walk_to_run
    com.ofit.protocol.Series.Kind.RUNNING -> com.ofit.app.R.string.series_kind_running
    com.ofit.protocol.Series.Kind.HIKING -> com.ofit.app.R.string.series_kind_hiking
}

/** Map Series.Level labels to string resource IDs for localization. */
fun seriesLevelLabelRes(level: com.ofit.protocol.Series.Level): Int = when (level) {
    com.ofit.protocol.Series.Level.BEGINNER -> com.ofit.app.R.string.series_level_beginner
    com.ofit.protocol.Series.Level.INTERMEDIATE -> com.ofit.app.R.string.series_level_intermediate
    com.ofit.protocol.Series.Level.ADVANCED -> com.ofit.app.R.string.series_level_advanced
}

/** Map Series.Source labels to string resource IDs for localization. */
fun seriesSourceLabelRes(source: com.ofit.protocol.Series.Source): Int = when (source) {
    com.ofit.protocol.Series.Source.BUILT_IN -> com.ofit.app.R.string.series_source_openfit
    com.ofit.protocol.Series.Source.COMMUNITY -> com.ofit.app.R.string.series_source_community
    com.ofit.protocol.Series.Source.MINE -> com.ofit.app.R.string.series_source_mine
}

/** Map a Series kind string (e.g. "Walking") to a localized string resource ID. */
fun seriesKindStringRes(kind: String): Int = when (kind.lowercase()) {
    "walking" -> com.ofit.app.R.string.series_kind_walking
    "walk to run" -> com.ofit.app.R.string.series_kind_walk_to_run
    "running" -> com.ofit.app.R.string.series_kind_running
    "hiking" -> com.ofit.app.R.string.series_kind_hiking
    else -> com.ofit.app.R.string.all_types
}

fun WorkoutRating.Rating?.matches(level: String, kind: String): Boolean {
    if (level == LEVEL_FILTERS[0] && kind == KIND_FILTERS[0]) return true
    if (this == null) return false
    return (level == LEVEL_FILTERS[0] || this.level.label == level) && (kind == KIND_FILTERS[0] || this.kind.label == kind)
}

/** Map a trail key to its localized name string resource ID. */
fun trailNameRes(key: String): Int = when (key) {
    "forest" -> com.ofit.app.R.string.trail_forest_name
    "pine" -> com.ofit.app.R.string.trail_pine_name
    "mountains" -> com.ofit.app.R.string.trail_mountains_name
    "autumn" -> com.ofit.app.R.string.trail_autumn_name
    "meadow" -> com.ofit.app.R.string.trail_meadow_name
    "fields" -> com.ofit.app.R.string.trail_fields_name
    "moor" -> com.ofit.app.R.string.trail_moor_name
    "desert" -> com.ofit.app.R.string.trail_desert_name
    "coast" -> com.ofit.app.R.string.trail_coast_name
    "town" -> com.ofit.app.R.string.trail_town_name
    "tuscany" -> com.ofit.app.R.string.trail_tuscany_name
    "tropics" -> com.ofit.app.R.string.trail_tropics_name
    else -> com.ofit.app.R.string.trail_forest_name
}

/** Map a trail key to its localized blurb string resource ID. */
fun trailBlurbRes(key: String): Int = when (key) {
    "forest" -> com.ofit.app.R.string.trail_forest_blurb
    "pine" -> com.ofit.app.R.string.trail_pine_blurb
    "mountains" -> com.ofit.app.R.string.trail_mountains_blurb
    "autumn" -> com.ofit.app.R.string.trail_autumn_blurb
    "meadow" -> com.ofit.app.R.string.trail_meadow_blurb
    "fields" -> com.ofit.app.R.string.trail_fields_blurb
    "moor" -> com.ofit.app.R.string.trail_moor_blurb
    "desert" -> com.ofit.app.R.string.trail_desert_blurb
    "coast" -> com.ofit.app.R.string.trail_coast_blurb
    "town" -> com.ofit.app.R.string.trail_town_blurb
    "tuscany" -> com.ofit.app.R.string.trail_tuscany_blurb
    "tropics" -> com.ofit.app.R.string.trail_tropics_blurb
    else -> com.ofit.app.R.string.trail_forest_blurb
}

/** Map a workout template name to its localized name string resource ID. */
fun templateNameRes(name: String): Int = when (name) {
    "Steady" -> com.ofit.app.R.string.template_steady_name
    "Intervals" -> com.ofit.app.R.string.template_intervals_name
    "Hill climb" -> com.ofit.app.R.string.template_hill_name
    "Pyramid" -> com.ofit.app.R.string.template_pyramid_name
    "Blank" -> com.ofit.app.R.string.template_blank_name
    else -> com.ofit.app.R.string.template_steady_name
}

/** Map a workout template name to its localized description string resource ID. */
fun templateDescRes(name: String): Int = when (name) {
    "Steady" -> com.ofit.app.R.string.template_steady_desc
    "Intervals" -> com.ofit.app.R.string.template_intervals_desc
    "Hill climb" -> com.ofit.app.R.string.template_hill_desc
    "Pyramid" -> com.ofit.app.R.string.template_pyramid_desc
    "Blank" -> com.ofit.app.R.string.template_blank_desc
    else -> com.ofit.app.R.string.template_steady_desc
}
