package com.ofit.app.workout

import android.content.Context
import com.ofit.app.R
import com.ofit.protocol.HeartRateCoach

/**
 * Display-only labels for the workout HUD.
 *
 * The HUD stores stable machine keys (enum names, stat ids) so that saved
 * settings survive a language change; these helpers turn those keys into the
 * user's language at render time.
 */

/** The user-facing name of a HUD stat, in the current language. */
fun HudStat.displayLabel(context: Context): String =
    context.getString(labelRes)

/** The user-facing name of a "Hold zone" aggressiveness, in the current language. */
fun HeartRateCoach.Aggressiveness.displayLabel(context: Context): String =
    context.getString(labelRes)

/** Maps the protocol enum (a pure JVM module, no resources) to the app's strings. */
val HeartRateCoach.Aggressiveness.labelRes: Int
    get() = when (this) {
        HeartRateCoach.Aggressiveness.GENTLE -> R.string.hud_coach_level_gentle
        HeartRateCoach.Aggressiveness.NORMAL -> R.string.hud_coach_level_normal
        HeartRateCoach.Aggressiveness.STRONG -> R.string.hud_coach_level_strong
    }

/** The user-facing name of a heart-rate zone (1..5), in the current language. */
fun Context.zoneName(zone: Int): String =
    when (zone) {
        1 -> getString(R.string.hud_zone_1)
        2 -> getString(R.string.hud_zone_2)
        3 -> getString(R.string.hud_zone_3)
        4 -> getString(R.string.hud_zone_4)
        else -> getString(R.string.hud_zone_5)
    }

/** The localized holding-zone banner shown while the coach is holding a zone. */
fun Context.holdingZoneBanner(zone: Int): String =
    getString(R.string.hud_hold_zone, zoneName(zone))

/**
 * The full localized holding-zone banner: zone name, coach level and the BPM band, with the
 * coach's note appended when there is one.
 */
fun Context.fullHoldingZoneBanner(
    zone: Int,
    level: HeartRateCoach.Aggressiveness,
    band: IntRange,
    note: String? = null,
): String {
    val base = getString(
        R.string.hud_hold_zone_full,
        zoneName(zone),
        level.displayLabel(this),
        "${band.first}–${band.last}",
    )
    return if (note.isNullOrBlank()) base else "$base · $note"
}
