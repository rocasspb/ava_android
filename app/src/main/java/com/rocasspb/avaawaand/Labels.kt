package com.rocasspb.avaawaand

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Display labels for data-driven codes.
 *
 * The codes in the bulletin data (danger levels, problem types, aspects, ...) are language-neutral
 * keys that logic compares against; they are never shown directly. Every place that shows one goes
 * through these lookups. An unknown code falls back to a readable form instead of failing.
 */

/** "Wind Slab" / "wind slab" / "wind_slab" -> "wind_slab". */
internal fun normalizeCode(code: String): String =
    code.trim().lowercase().replace(Regex("[\\s-]+"), "_")

/** "very_high" -> "Very High". Used only for codes with no translation. */
internal fun humanizeCode(code: String): String =
    code.replace("_", " ").split(" ").joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }

@StringRes
fun dangerLabelRes(code: String): Int? = when (normalizeCode(code)) {
    "low", "1" -> R.string.danger_low
    "moderate", "2" -> R.string.danger_moderate
    "considerable", "3" -> R.string.danger_considerable
    "high", "4" -> R.string.danger_high
    "very_high", "5" -> R.string.danger_very_high
    else -> null
}

@StringRes
fun problemLabelRes(code: String): Int? = when (normalizeCode(code)) {
    "new_snow" -> R.string.problem_new_snow
    "wind_slab" -> R.string.problem_wind_slab
    "persistent_weak_layers" -> R.string.problem_persistent_weak_layers
    "gliding_snow" -> R.string.problem_gliding_snow
    "wet_snow" -> R.string.problem_wet_snow
    "cornices" -> R.string.problem_cornices
    "no_distinct_avalanche_problem" -> R.string.problem_no_distinct_avalanche_problem
    else -> null
}

@StringRes
fun aspectLabelRes(code: String): Int? = when (code.trim().uppercase()) {
    "N" -> R.string.aspect_n
    "NE" -> R.string.aspect_ne
    "E" -> R.string.aspect_e
    "SE" -> R.string.aspect_se
    "S" -> R.string.aspect_s
    "SW" -> R.string.aspect_sw
    "W" -> R.string.aspect_w
    "NW" -> R.string.aspect_nw
    else -> null
}

@StringRes
fun stabilityLabelRes(code: String): Int? = when (normalizeCode(code)) {
    "very_poor" -> R.string.stability_very_poor
    "poor" -> R.string.stability_poor
    "fair" -> R.string.stability_fair
    "good" -> R.string.stability_good
    else -> null
}

@StringRes
fun frequencyLabelRes(code: String): Int? = when (normalizeCode(code)) {
    "none" -> R.string.frequency_none
    "few" -> R.string.frequency_few
    "some" -> R.string.frequency_some
    "many" -> R.string.frequency_many
    else -> null
}

@Composable
fun dangerLabel(code: String): String =
    dangerLabelRes(code)?.let { stringResource(it) } ?: humanizeCode(code)

@Composable
fun problemLabel(code: String): String =
    problemLabelRes(code)?.let { stringResource(it) } ?: humanizeCode(normalizeCode(code))

@Composable
fun aspectLabel(code: String): String =
    aspectLabelRes(code)?.let { stringResource(it) } ?: code

@Composable
fun stabilityLabel(code: String): String =
    stabilityLabelRes(code)?.let { stringResource(it) } ?: code

@Composable
fun frequencyLabel(code: String): String =
    frequencyLabelRes(code)?.let { stringResource(it) } ?: code
