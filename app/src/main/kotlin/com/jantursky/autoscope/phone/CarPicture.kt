package com.jantursky.autoscope.phone

import androidx.annotation.StringRes
import com.jantursky.autoscope.CarTelemetry
import com.jantursky.autoscope.R
import com.jantursky.autoscope.Reading
import com.jantursky.autoscope.core.Snapshot
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Pure mapping from typed car values and the report to what the Car tab draws and lists. */

enum class LinkKind { PROJECTION, NATIVE, NONE }

enum class EnergyKind(@StringRes val label: Int) { BATTERY(R.string.energy_battery), FUEL(R.string.energy_fuel) }

data class Energy(val kind: EnergyKind, val fraction: Float) {
    val percent: Int get() = (fraction * 100).roundToInt()
}

/** [CLOSED] is a known port that is neither open nor plugged in. */
enum class ChargePort { UNKNOWN, CLOSED, OPEN, CONNECTED }

/** Acceleration in g, scaled down to the unit circle when stronger than 1 g. x is right, y is up. */
data class GForce(val x: Float, val y: Float)

data class CarPicture(
    val title: UiText,
    val subtitle: UiText?,
    val headingDegrees: Float?,
    val link: LinkKind,
    val energy: Energy?,
    val rangeKm: Int?,
    val chargePort: ChargePort,
    val speedKmh: Int?,
    val gForce: GForce?,
    val rows: List<RowModel>,
)

private const val MS_TO_KMH = 3.6f
private val COMPASS = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")

fun linkKind(snapshot: Snapshot): LinkKind = connectionPill(snapshot).link

/** Smallest signed turn in degrees (-180..180) that takes [from] to [to]. */
fun shortestTurn(from: Float, to: Float): Float = ((to - from + 180f) % 360f + 360f) % 360f - 180f

fun carPicture(telemetry: CarTelemetry, snapshot: Snapshot): CarPicture {
    val t = telemetry
    val readings = listOf(
        t.make, t.model, t.year, t.headingDegrees, t.speedMetersPerSecond, t.fuelFraction, t.batteryFraction,
        t.rangeMeters, t.chargePortOpen, t.chargePortConnected, t.gForceX, t.gForceY,
    )
    val noSession = readings.none { it.ok || it.reason != NO_CAR_SESSION }
    val name = listOfNotNull(t.make.valueIfOk(), t.model.valueIfOk(), t.year.valueIfOk()?.toString())
        .filter { it.isNotBlank() }.joinToString(" ")
    val energy = energy(t)
    val rangeKm = t.rangeMeters.valueIfOk()?.let { (it / 1000f).roundToInt() }
    val port = chargePort(t)
    val speedKmh = t.speedMetersPerSecond.valueIfOk()?.let { (it * MS_TO_KMH).roundToInt() }
    val g = gForce(t)
    val heading = t.headingDegrees.valueIfOk()
    return CarPicture(
        title = when {
            noSession -> text(R.string.car_no_session)
            name.isEmpty() -> text(R.string.car_unnamed)
            else -> name.raw()
        },
        subtitle = text(R.string.car_no_session_hint).takeIf { noSession },
        headingDegrees = heading,
        link = linkKind(snapshot),
        energy = energy,
        rangeKm = rangeKm,
        chargePort = port,
        speedKmh = speedKmh,
        gForce = g,
        rows = listOf(
            row("make", R.string.row_make, t.make, t.make.valueIfOk()?.raw()),
            row("model", R.string.row_model, t.model, t.model.valueIfOk()?.raw()),
            row("year", R.string.row_year, t.year, t.year.valueIfOk()?.toString()?.raw()),
            row("heading", R.string.row_heading, t.headingDegrees, heading?.let(::headingText)),
            row("speed", R.string.row_speed, t.speedMetersPerSecond, speedKmh?.let { text(R.string.value_kmh, it) }),
            row("energy", R.string.row_energy, if (t.batteryFraction.ok || !t.fuelFraction.ok) t.batteryFraction else t.fuelFraction,
                energy?.let { text(R.string.value_energy, text(it.kind.label), it.percent) }),
            row("range", R.string.row_range, t.rangeMeters, rangeKm?.let { text(R.string.value_km, it) }),
            row("charge_port", R.string.row_charge_port, if (t.chargePortOpen.ok) t.chargePortOpen else t.chargePortConnected, chargePortText(port, t)),
            row("g_force", R.string.row_g_force, if (t.gForceX.ok) t.gForceY else t.gForceX, gForceText(t)),
        ),
    )
}

private fun <T> Reading<T>.valueIfOk(): T? = value.takeIf { ok }

private fun energy(t: CarTelemetry): Energy? {
    t.batteryFraction.valueIfOk()?.let { return Energy(EnergyKind.BATTERY, it.coerceIn(0f, 1f)) }
    return t.fuelFraction.valueIfOk()?.let { Energy(EnergyKind.FUEL, it.coerceIn(0f, 1f)) }
}

private fun chargePort(t: CarTelemetry): ChargePort = when {
    t.chargePortConnected.valueIfOk() == true -> ChargePort.CONNECTED
    t.chargePortOpen.valueIfOk() == true -> ChargePort.OPEN
    t.chargePortOpen.ok || t.chargePortConnected.ok -> ChargePort.CLOSED
    else -> ChargePort.UNKNOWN
}

private fun chargePortText(port: ChargePort, t: CarTelemetry): UiText? = when (port) {
    ChargePort.UNKNOWN -> null
    ChargePort.CONNECTED -> text(R.string.port_connected)
    ChargePort.OPEN -> text(R.string.port_open)
    ChargePort.CLOSED -> text(if (t.chargePortOpen.ok) R.string.port_closed else R.string.port_not_connected)
}

private fun gForce(t: CarTelemetry): GForce? {
    val x = t.gForceX.valueIfOk() ?: return null
    val y = t.gForceY.valueIfOk() ?: return null
    val strength = hypot(x, y)
    return if (strength > 1f) GForce(x / strength, y / strength) else GForce(x, y)
}

private fun gForceText(t: CarTelemetry): UiText? {
    val x = t.gForceX.valueIfOk() ?: return null
    val y = t.gForceY.valueIfOk() ?: return null
    return text(R.string.value_g_force, x, y)
}

private fun headingText(degrees: Float): UiText {
    val normalized = Math.floorMod(degrees.roundToInt(), 360)
    return text(R.string.value_heading, normalized, COMPASS[((normalized + 22) / 45) % 8])
}

/** [text] non-null means the reading is usable; otherwise the row shows why it is missing. */
private fun row(key: String, @StringRes label: Int, source: Reading<*>, value: UiText?) = RowModel(
    key = key,
    label = text(label),
    value = value ?: "-".raw(),
    reason = source.reason.takeIf { value == null }?.raw(),
    style = if (value == null) statusStyle(source.status, source.reason) else StatusStyle.NONE,
)
