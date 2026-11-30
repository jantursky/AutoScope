package com.jantursky.autoscope.phone

import com.jantursky.autoscope.R
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ID_PATTERN = Regex("""autoscope-(\d{8}-\d{6}-\d{3})-(.*)""")
private val STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")

/**
 * Title, date, how long ago ([relative], null for foreign ids) and the user's note (null when none) of a saved report row.
 */
data class SavedReportLabel(val title: UiText, val date: String, val relative: UiText?, val note: String? = null) {
    /** "30 Nov, 12:00:01  ·  5 min ago", or null when the id carries no time. */
    val whenText: UiText? get() = relative?.let { text(R.string.report_when, date, it) }

    /** Short name that tells reports apart in a comparison: the note when there is one, else the title, then the date. */
    val name: UiText get() {
        val first = note?.raw() ?: title
        return if (date.isEmpty()) first else text(R.string.report_name, first, date)
    }
}

/** Instant encoded in a report id ("autoscope-yyyyMMdd-HHmmss-SSS-reason", UTC), or null for foreign ids. */
fun reportInstant(id: String): Instant? {
    val stamp = ID_PATTERN.matchEntire(id)?.groupValues?.get(1) ?: return null
    return runCatching { LocalDateTime.parse(stamp, STAMP).toInstant(ZoneOffset.UTC) }.getOrNull()
}

/** "just now", "5 min ago", "3 h ago", "2 d ago". */
fun relativeTime(then: Instant, now: Instant): UiText {
    val minutes = (now.epochSecond - then.epochSecond).coerceAtLeast(0) / 60
    return when {
        minutes < 1 -> text(R.string.relative_now)
        minutes < 60 -> text(R.string.relative_minutes, minutes)
        minutes < 60 * 24 -> text(R.string.relative_hours, minutes / 60)
        else -> text(R.string.relative_days, minutes / (60 * 24))
    }
}

/** Slug prefixes of the "Connection: <type>" reasons that [ConnectionSnapshotter] saves, in id form (the slug is cut at 32 chars). */
private val CONNECTION_TITLES = listOf(
    "connection-not-connected" to R.string.report_disconnected,
    "connection-projection" to R.string.report_connected_projection,
    "connection-native" to R.string.report_connected_native,
)

/** Reason part of the id as a title: connection reasons read as events, others as "phone-button" becomes "Phone button". */
internal fun reportTitle(id: String): UiText {
    val slug = ID_PATTERN.matchEntire(id)?.groupValues?.get(2).orEmpty()
    CONNECTION_TITLES.firstOrNull { slug.startsWith(it.first) }?.let { return text(it.second) }
    return slug.replace('-', ' ').replaceFirstChar { it.titlecase(Locale.ROOT) }.ifEmpty { id }.raw()
}

fun savedReportLabel(id: String, now: Instant, zone: ZoneId, locale: Locale, note: String? = null): SavedReportLabel {
    val instant = reportInstant(id) ?: return SavedReportLabel(id.raw(), "", null, note)
    val clock = DateTimeFormatter.ofPattern("d MMM, HH:mm:ss", locale).withZone(zone).format(instant)
    return SavedReportLabel(reportTitle(id), clock, relativeTime(instant, now), note)
}
