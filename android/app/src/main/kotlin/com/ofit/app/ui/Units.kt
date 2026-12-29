package com.ofit.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ofit.app.R
import com.ofit.protocol.UnitSystem

/**
 * Localized unit labels for the [UnitSystem] display choice.
 *
 * [UnitSystem] lives in the pure JVM protocol module, which has no Android resources and can only
 * offer English unit names, so the app maps them to string resources here. This is display only:
 * the protocol still stores and checks every speed and gradient in km/h and per cent, so changing
 * the language can never change what is sent to the machine.
 */

/** The speed unit: "km/h" or "mph". */
@Composable
fun UnitSystem.speedUnitLabel(): String = stringResource(
    if (this == UnitSystem.IMPERIAL) R.string.unit_speed_mph else R.string.unit_speed_kmh,
)

/** The distance unit written out, for a tile label: "km" or "miles". */
@Composable
fun UnitSystem.distanceUnitLongLabel(): String = stringResource(
    if (this == UnitSystem.IMPERIAL) R.string.unit_distance_miles else R.string.unit_distance_km,
)

/** The pace unit: "/km" or "/mi". */
@Composable
fun UnitSystem.paceUnitLabel(): String = stringResource(
    if (this == UnitSystem.IMPERIAL) R.string.unit_pace_mi else R.string.unit_pace_km,
)