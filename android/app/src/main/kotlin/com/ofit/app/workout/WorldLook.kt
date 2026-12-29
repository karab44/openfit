package com.ofit.app.workout

import android.content.Context
import com.ofit.app.R
import kotlin.random.Random

/**
 * How the 3D trail looks (user request 2026-11-25): the landscape, the time of day and the
 * weather, each picked before Start or left to "Surprise me". Keys match the trail page's
 * parameters (assets/world/world.js).
 */
data class WorldLook(val land: String, val time: String, val weather: String) {
    companion object {
        const val SURPRISE = "surprise"
        /** The nine biomes, named as on the Virtual trails screen ([com.ofit.protocol.TrailProgram]). */
        val LANDS = com.ofit.protocol.TrailProgram.TRAILS.map { it.key to it.name }
        val TIMES = listOf("morning" to "Morning", "day" to "Day", "sunset" to "Sunset", "night" to "Night")
        val WEATHERS = listOf("clear" to "Clear", "overcast" to "Overcast", "fog" to "Fog", "rain" to "Rain", "snow" to "Snow")

        private const val PREFS = "ofit_videos"

        /** The runner's choices, each a key or [SURPRISE] (the default). */
        fun choices(context: Context): WorldLook {
            val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            return WorldLook(
                p.getString("world_land", SURPRISE) ?: SURPRISE,
                p.getString("world_time", SURPRISE) ?: SURPRISE,
                p.getString("world_weather", SURPRISE) ?: SURPRISE,
            )
        }

        fun save(context: Context, look: WorldLook) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("world_land", look.land).putString("world_time", look.time).putString("world_weather", look.weather).apply()
        }

        /**
         * A real look from the choices: each "Surprise me" is drawn from [random]. Clear weather is
         * the most likely surprise, and snow the least, so a surprise is mostly a nice day out.
         */
        fun resolve(choices: WorldLook, random: Random): WorldLook = WorldLook(
            land = choices.land.takeIf { it != SURPRISE } ?: LANDS.random(random).first,
            time = choices.time.takeIf { it != SURPRISE } ?: listOf("morning", "day", "day", "day", "sunset", "night").random(random),
            weather = choices.weather.takeIf { it != SURPRISE }
                ?: listOf("clear", "clear", "clear", "clear", "overcast", "overcast", "fog", "rain", "rain", "snow").random(random),
        )

        fun label(list: List<Pair<String, String>>, key: String) = list.firstOrNull { it.first == key }?.second ?: key

        /** Map trail key to string resource ID for localized trail name. */
        fun landLabelRes(key: String): Int = when (key) {
            "forest" -> R.string.trail_forest
            "pine" -> R.string.trail_pine
            "mountains" -> R.string.trail_mountains
            "autumn" -> R.string.trail_autumn
            "meadow" -> R.string.trail_meadow
            "fields" -> R.string.trail_fields
            "moor" -> R.string.trail_moor
            "desert" -> R.string.trail_desert
            "coast" -> R.string.trail_coast
            "town" -> R.string.trail_town
            "tuscany" -> R.string.trail_tuscany
            "tropics" -> R.string.trail_tropics
            else -> R.string.trail_forest
        }

        /** Map time key to string resource ID for localized time label. */
        fun timeLabelRes(key: String): Int = when (key) {
            "morning" -> R.string.time_morning
            "day" -> R.string.time_day
            "sunset" -> R.string.time_sunset
            "night" -> R.string.time_night
            else -> R.string.time_day
        }

        /** Map weather key to string resource ID for localized weather label. */
        fun weatherLabelRes(key: String): Int = when (key) {
            "clear" -> R.string.weather_clear
            "overcast" -> R.string.weather_overcast
            "fog" -> R.string.weather_fog
            "rain" -> R.string.weather_rain
            "snow" -> R.string.weather_snow
            else -> R.string.weather_clear
        }

        /** Map trail key to string resource ID for localized trail blurb. */
        fun blurbLabelRes(key: String): Int = when (key) {
            "forest" -> R.string.trail_blurb_forest
            "pine" -> R.string.trail_blurb_pine
            "mountains" -> R.string.trail_blurb_mountains
            "autumn" -> R.string.trail_blurb_autumn
            "meadow" -> R.string.trail_blurb_meadow
            "fields" -> R.string.trail_blurb_fields
            "moor" -> R.string.trail_blurb_moor
            "desert" -> R.string.trail_blurb_desert
            "coast" -> R.string.trail_blurb_coast
            "town" -> R.string.trail_blurb_town
            "tuscany" -> R.string.trail_blurb_tuscany
            "tropics" -> R.string.trail_blurb_tropics
            else -> R.string.trail_blurb_forest
        }

        /** Map running effort to string resource ID for localized label. */
        fun trailEffortLabelRes(effort: com.ofit.protocol.TrailProgram.Effort): Int = when (effort) {
            com.ofit.protocol.TrailProgram.Effort.WALK -> R.string.trail_effort_walk
            com.ofit.protocol.TrailProgram.Effort.BRISK -> R.string.trail_effort_brisk
            com.ofit.protocol.TrailProgram.Effort.JOG -> R.string.trail_effort_jog
            com.ofit.protocol.TrailProgram.Effort.RUN -> R.string.trail_effort_run
            com.ofit.protocol.TrailProgram.Effort.FAST -> R.string.trail_effort_fast
        }

        /** Map cycling effort to string resource ID for localized label. */
        fun rideEffortLabelRes(effort: com.ofit.protocol.RideTrailProgram.Effort): Int = when (effort) {
            com.ofit.protocol.RideTrailProgram.Effort.EASY -> R.string.ride_effort_easy
            com.ofit.protocol.RideTrailProgram.Effort.STEADY -> R.string.ride_effort_steady
            com.ofit.protocol.RideTrailProgram.Effort.TEMPO -> R.string.ride_effort_tempo
            com.ofit.protocol.RideTrailProgram.Effort.HARD -> R.string.ride_effort_hard
        }
    }
}
