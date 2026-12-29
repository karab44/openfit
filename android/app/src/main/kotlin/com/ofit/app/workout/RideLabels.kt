package com.ofit.app.workout

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ofit.app.R
import com.ofit.protocol.RideProgram
import com.ofit.protocol.RideTrailProgram
import com.ofit.protocol.TrailProgram

/**
 * Maps the stable English labels that live in the pure JVM `protocol` module onto this app's string
 * resources, the same way [WorldLook.landLabelRes] does for landscapes.
 *
 * The protocol module has no Android resources, and its tests assert on the exact English labels, so
 * those labels are never translated in place. Every screen that shows one looks it up here instead:
 * the data stays canonical, and the UI stays localizable.
 */
object RideLabels {

    /** The cycling effort chips: Easy, Steady, Tempo, Hard. */
    @StringRes
    fun effortLabelRes(effort: RideTrailProgram.Effort): Int = when (effort) {
        RideTrailProgram.Effort.EASY -> R.string.ride_effort_easy
        RideTrailProgram.Effort.STEADY -> R.string.ride_effort_steady
        RideTrailProgram.Effort.TEMPO -> R.string.ride_effort_tempo
        RideTrailProgram.Effort.HARD -> R.string.ride_effort_hard
    }

    /** The walking effort chips: Walk, Brisk walk, Jog, Run, Fast run. */
    @StringRes
    fun trailEffortLabelRes(effort: TrailProgram.Effort): Int = when (effort) {
        TrailProgram.Effort.WALK -> R.string.trail_effort_walk
        TrailProgram.Effort.BRISK -> R.string.trail_effort_brisk
        TrailProgram.Effort.JOG -> R.string.trail_effort_jog
        TrailProgram.Effort.RUN -> R.string.trail_effort_run
        TrailProgram.Effort.FAST -> R.string.trail_effort_fast
    }

    /**
     * A ride step's name, as the protocol spells it in English. Returns null for a step the app did
     * not author (a user's own workout, or a video's), so the caller can show the raw name instead of
     * inventing a translation for it.
     */
    @StringRes
    fun stepLabelRes(label: String): Int? = when (label) {
        "Warm-up" -> R.string.ride_step_warm_up
        "Cool-down" -> R.string.ride_step_cool_down
        "Push" -> R.string.ride_step_push
        "Ride" -> R.string.ride_step_ride
        else -> null
    }

    /**
     * A video ride's title, place and blurb, keyed by the video's YouTube id. Returns null when the
     * video is not one of the built-in ones (a link the user pasted), so the caller shows the raw
     * protocol value.
     */
    @StringRes
    fun videoTitleRes(id: String): Int? = when (id) {
        "v30uG7yFf4g" -> R.string.ride_video_allgau_title
        "AX8sC_kR46M" -> R.string.ride_video_autumn_title
        "oyHU84nY3CY" -> R.string.ride_video_heiligenblut_title
        "70eKJysb1Zs" -> R.string.ride_video_england_title
        "bspsWfRnEzI" -> R.string.ride_video_gravel_title
        "MlXB6WTtuc4" -> R.string.ride_video_stationary_title
        "cmeAyWi5A7M" -> R.string.ride_video_spain_title
        else -> null
    }

    @StringRes
    fun videoPlaceRes(id: String): Int? = when (id) {
        "v30uG7yFf4g", "AX8sC_kR46M" -> R.string.ride_video_place_bavaria
        "oyHU84nY3CY" -> R.string.ride_video_place_austria
        "70eKJysb1Zs" -> R.string.ride_video_place_england
        "bspsWfRnEzI" -> R.string.ride_video_place_germany
        "MlXB6WTtuc4" -> R.string.ride_video_place_scenic_route
        "cmeAyWi5A7M" -> R.string.ride_video_place_spain
        else -> null
    }

    @StringRes
    fun videoBlurbRes(id: String): Int? = when (id) {
        "v30uG7yFf4g" -> R.string.ride_video_allgau_blurb
        "AX8sC_kR46M" -> R.string.ride_video_autumn_blurb
        "oyHU84nY3CY" -> R.string.ride_video_heiligenblut_blurb
        "70eKJysb1Zs" -> R.string.ride_video_england_blurb
        "bspsWfRnEzI" -> R.string.ride_video_gravel_blurb
        "MlXB6WTtuc4" -> R.string.ride_video_stationary_blurb
        "cmeAyWi5A7M" -> R.string.ride_video_spain_blurb
        else -> null
    }

    /**
     * The seven power zones, by number. [PowerZones.ZONES] carries the English names because the
     * protocol module has no resources and its tests assert on them, so the UI looks them up here.
     */
    @StringRes
    fun powerZoneRes(zone: Int): Int = when (zone.coerceIn(1, 7)) {
        1 -> R.string.power_zone_1
        2 -> R.string.power_zone_2
        3 -> R.string.power_zone_3
        4 -> R.string.power_zone_4
        5 -> R.string.power_zone_5
        6 -> R.string.power_zone_6
        else -> R.string.power_zone_7
    }

    /**
     * The protocol builds a workout's name as "Name · N min", so the part before the separator is the
     * workout's identity and the part after it is display. Keying on the identity keeps every lookup
     * working whatever the language, and keeps working if a workout's length changes.
     */
    private fun programKey(program: RideProgram): String = program.name.substringBefore(" · ")

    /** The ramp test, the one workout whose FTP comes from the rider's best minute rather than a block. */
    private const val RAMP_TEST = "Ramp test"

    /**
     * Whether [program] is the ramp test. This replaces matching on the displayed name, which broke
     * as soon as the name was translated: the protocol's canonical name is the identity, not the label.
     */
    fun isRampTest(program: RideProgram): Boolean = programKey(program) == RAMP_TEST

    /** A workout's name, or null when the app did not author it (a user's own workout). */
    @StringRes
    fun programNameRes(program: RideProgram): Int? = when (programKey(program)) {
        "Endurance" -> R.string.ride_w_endurance
        "Tempo" -> R.string.ride_w_tempo
        "Sweet spot" -> R.string.ride_w_sweet_spot
        "Threshold" -> R.string.ride_w_threshold
        "VO2 max" -> R.string.ride_w_vo2
        "Over-unders" -> R.string.ride_w_over_unders
        "Climbs" -> R.string.ride_w_climbs
        "Pyramid" -> R.string.ride_w_pyramid
        "Recovery spin" -> R.string.ride_w_recovery_spin
        "FTP test" -> R.string.ride_w_ftp_test
        "Ramp test" -> R.string.ride_w_ramp_test
        else -> null
    }

    /** A workout's description, or null when the app did not author it. */
    @StringRes
    fun programDescriptionRes(program: RideProgram): Int? = when (programKey(program)) {
        "Endurance" -> R.string.ride_w_endurance_desc
        "Tempo" -> R.string.ride_w_tempo_desc
        "Sweet spot" -> R.string.ride_w_sweet_spot_desc
        "Threshold" -> R.string.ride_w_threshold_desc
        "VO2 max" -> R.string.ride_w_vo2_desc
        "Over-unders" -> R.string.ride_w_over_unders_desc
        "Climbs" -> R.string.ride_w_climbs_desc
        "Pyramid" -> R.string.ride_w_pyramid_desc
        "Recovery spin" -> R.string.ride_w_recovery_spin_desc
        "FTP test" -> R.string.ride_w_ftp_test_desc
        "Ramp test" -> R.string.ride_w_ramp_test_desc
        else -> null
    }

    /**
     * A workout's title as the rider should see it, "Name · N min", with the minutes localized too.
     * Falls back to the protocol's English name for a workout the app did not author.
     */
    @Composable
    fun programTitle(program: RideProgram): String {
        val res = programNameRes(program) ?: return program.name
        return stringResource(res) + " " + stringResource(R.string.ride_workout_minutes, program.minutes)
    }

    /** A workout's description, falling back to the protocol's English one. */
    @Composable
    fun programDescription(program: RideProgram): String {
        val res = programDescriptionRes(program) ?: return program.description
        return stringResource(res)
    }
}