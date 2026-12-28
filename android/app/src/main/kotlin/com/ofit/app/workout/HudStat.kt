package com.ofit.app.workout

import com.ofit.app.R

/**
 * What a top-bar tile can show (spec 002, R3). Only metrics this treadmill really reports, or that
 * ofit works out itself; no RPM / target RPM (bike and rower metrics).
 *
 * [name] is the stable identifier persisted in [WorkoutPrefs.hudStat] and used by
 * [WorkoutPrefs.hudStat] to round-trip the selection. [labelRes] is the localized
 * display label resolved at render time via [HudLabels.HudStat.displayLabel].
 */
enum class HudStat(val labelRes: Int) {
    INCLINE(R.string.hud_stat_incline),
    DISTANCE(R.string.hud_stat_distance),
    AVG_PACE(R.string.hud_stat_avg_pace),
    REMAINING(R.string.hud_stat_remaining),
    ELAPSED(R.string.hud_stat_elapsed),
    CALORIES(R.string.hud_stat_calories),
    VERT_GAIN(R.string.hud_stat_vert_gain),
    SPEED(R.string.hud_stat_speed),
    HEART_RATE(R.string.hud_stat_heart_rate),
    AVG_HEART_RATE(R.string.hud_stat_avg_heart_rate),
    ;

    companion object {
        /** The reference's seven, in its order. */
        val DEFAULT = listOf(INCLINE, DISTANCE, AVG_PACE, REMAINING, CALORIES, VERT_GAIN, SPEED)

        /** Fewer than this and the bar stops being useful; more and it no longer fits the tablet. */
        const val MIN_TILES = 3
        const val MAX_TILES = 8

        /** Read a saved list, dropping anything unknown; falls back to the default. */
        fun parse(saved: String?): List<HudStat> {
            if (saved.isNullOrBlank()) return DEFAULT
            val list = saved.split(',').mapNotNull { name -> entries.firstOrNull { it.name == name.trim() } }.distinct()
            return if (list.size >= MIN_TILES) list.take(MAX_TILES) else DEFAULT
        }

        fun format(list: List<HudStat>): String = list.joinToString(",") { it.name }
    }
}
