package com.jantursky.autoscope.phone

import androidx.annotation.StringRes
import com.jantursky.autoscope.CarTelemetry
import com.jantursky.autoscope.R
import com.jantursky.autoscope.Reading
import com.jantursky.autoscope.core.Field
import com.jantursky.autoscope.core.Group
import com.jantursky.autoscope.core.Snapshot
import com.jantursky.autoscope.core.Status

internal const val TOUCH_TESTER_LABEL = "Touch tester"

/** A car value that has no reading, with the short reason and how calmly to show it. */
data class MissingValue(val label: UiText, val reason: UiText, val style: StatusStyle)

/**
 * One-glance summary of how well this car session works. [tone] is amber only for real problems (a missing
 * permission, a touch tester without a surface); values the car simply does not report are listed but calm.
 */
data class CarVerdict(
    val word: UiText,
    val tone: Tone,
    val summary: UiText,
    val link: LinkKind,
    val hardwareOk: Int,
    val hardwareTotal: Int,
    val missing: List<MissingValue>,
    val touch: UiText,
    val touchStyle: StatusStyle,
)

/** Everything the Car tab draws, computed together so one state change updates the page once. */
data class CarPageModel(val picture: CarPicture, val verdict: CarVerdict, val wifi: WifiQuality)

fun carPageModel(telemetry: CarTelemetry, snapshot: Snapshot) =
    CarPageModel(carPicture(telemetry, snapshot), carVerdict(snapshot, telemetry), wifiQuality(snapshot))

fun carVerdict(snapshot: Snapshot, telemetry: CarTelemetry): CarVerdict {
    val link = linkKind(snapshot)
    val hardware = snapshot.fields(Group.HARDWARE)
    val touch = snapshot.fields(Group.TOUCH).firstOrNull { it.label == TOUCH_TESTER_LABEL }
    val connected = link != LinkKind.NONE
    val missing = if (connected) missingValues(telemetry) else emptyList()
    val touchProblem = connected && touch != null && touch.status == Status.UNAVAILABLE && touch.reason != NO_CAR_SESSION
    // Connected, but the car-app side never started: the host only runs AutoScope as a media app (a sideloaded
    // Car App Library app is refused by real cars), so no car value can exist.
    val mediaOnly = connected && hardware.isNotEmpty() && hardware.all { it.reason == NO_CAR_SESSION }
    val problem = touchProblem || missing.any { it.style == StatusStyle.WARNING }
    val (word, tone, summary) = when {
        !connected -> Triple(text(R.string.verdict_no_session), Tone.IDLE, text(R.string.verdict_no_session_summary))
        mediaOnly -> Triple(text(R.string.verdict_media_only), Tone.IDLE, text(R.string.verdict_media_only_summary))
        problem -> Triple(text(R.string.verdict_partly), Tone.WARNING, text(R.string.verdict_partly_summary))
        else -> Triple(text(R.string.verdict_ready), Tone.GOOD, text(R.string.verdict_ready_summary))
    }
    return CarVerdict(
        word = word,
        tone = tone,
        summary = summary,
        link = link,
        hardwareOk = hardware.count { it.status == Status.OK },
        hardwareTotal = hardware.size,
        missing = missing,
        touch = touchText(touch),
        touchStyle = touch?.let(::statusStyle) ?: StatusStyle.MUTED,
    )
}

/** Rows of the verdict card; none without a car session, where the verdict word says it all. */
fun verdictRows(verdict: CarVerdict): List<RowModel> {
    if (verdict.link == LinkKind.NONE) return emptyList()
    val count = if (verdict.hardwareTotal == 0) "-".raw() else text(R.string.car_values_count, verdict.hardwareOk, verdict.hardwareTotal)
    return listOf(
        RowModel("link", text(R.string.row_link), linkText(verdict.link), null, StatusStyle.NONE),
        RowModel("values", text(R.string.car_values), count, null, StatusStyle.NONE),
        RowModel("touch", text(R.string.touch_tester), verdict.touch, null, verdict.touchStyle),
    ) + verdict.missing.mapIndexed { index, it -> RowModel("missing:$index", it.label, it.reason, null, it.style) }
}

private fun linkText(link: LinkKind) = when (link) {
    LinkKind.PROJECTION -> text(R.string.link_projection)
    LinkKind.NATIVE -> text(R.string.link_native)
    LinkKind.NONE -> text(R.string.pill_not_connected)
}

private fun touchText(touch: Field?): UiText = when {
    touch == null -> text(R.string.reason_not_reported)
    touch.status == Status.OK -> (touch.value ?: "-").raw()
    else -> shortReason(touch.status, touch.reason, unavailable = R.string.reason_not_available)
}

private fun missingValues(t: CarTelemetry): List<MissingValue> {
    val energy = if (t.batteryFraction.ok || !t.fuelFraction.ok) t.batteryFraction else t.fuelFraction
    val port = if (t.chargePortOpen.ok) t.chargePortOpen else t.chargePortConnected
    val readings = listOf(
        R.string.missing_car_model to t.make, R.string.row_heading to t.headingDegrees, R.string.row_speed to t.speedMetersPerSecond,
        R.string.missing_energy_level to energy, R.string.row_range to t.rangeMeters, R.string.missing_ev_charge_port to port,
        R.string.row_g_force to t.gForceX,
    )
    return readings.filterNot { it.second.ok }.map { (label, reading) ->
        MissingValue(text(label), shortReason(reading), statusStyle(reading.status, reading.reason))
    }
}

private fun shortReason(reading: Reading<*>) = shortReason(reading.status, reading.reason)

/** Few-word reason: the full texts live in the group pages. */
internal fun shortReason(status: Status, reason: String?, @StringRes unavailable: Int = R.string.reason_not_reported): UiText = text(
    when (status) {
        Status.OK -> R.string.reason_ok
        Status.PERMISSION_MISSING -> R.string.reason_permission_missing
        Status.NOT_SUPPORTED_BY_HOST -> R.string.reason_not_supported
        Status.UNAVAILABLE -> if (reason == NO_CAR_SESSION) R.string.reason_no_session else unavailable
    },
)
