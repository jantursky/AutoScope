package com.jantursky.autoscope.core

import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** A saved report: the JSON and text twins share one [id]. [note] is the user's short label, null when none. */
data class SavedReport(val id: String, val json: File, val text: File, val note: String? = null)

/** Longest note the user can attach to a report. */
const val NOTE_MAX_LENGTH = 60

/** Writes reports into [dir] (the app's files directory). Local only, nothing leaves the device. */
class ReportStore(private val dir: File, private val clock: Clock = Clock.systemUTC()) {

    fun save(snapshot: Snapshot, reason: String): SavedReport {
        dir.mkdirs()
        val now = clock.millis()
        val id = "autoscope-${STAMP.format(Instant.ofEpochMilli(now))}-${slug(reason)}"
        val json = File(dir, "$id.json").apply { writeText(ReportFormat.json(snapshot, now, reason)) }
        val text = File(dir, "$id.txt").apply { writeText(ReportFormat.text(snapshot, now, reason)) }
        return SavedReport(id, json, text)
    }

    /** Newest first. */
    fun list(): List<SavedReport> =
        dir.listFiles { f -> f.name.startsWith("autoscope-") && f.extension == "json" }.orEmpty()
            .map { SavedReport(it.nameWithoutExtension, it, File(dir, it.nameWithoutExtension + ".txt"), readNote(it)) }
            .filter { it.text.exists() }
            .sortedByDescending { it.id }

    /**
     * Sets or clears (blank) the note of [report] in its JSON twin only, so the text twin and old diffs stay valid.
     * The note is trimmed and cut to [NOTE_MAX_LENGTH]. Returns the report as it is now stored.
     */
    fun setNote(report: SavedReport, note: String): SavedReport {
        val clean = note.trim().take(NOTE_MAX_LENGTH).ifEmpty { null }
        val json = report.json.readText()
        // The note sits before "groups", so only the header is touched and field values cannot match.
        val split = json.indexOf(GROUPS_KEY).takeIf { it >= 0 } ?: return report
        val head = json.substring(0, split).replace(NOTE_PATTERN, "")
        val noted = if (clean == null) head else head + ",\"note\":" + ReportFormat.quote(clean)
        report.json.writeText(noted + json.substring(split))
        return report.copy(note = clean)
    }

    private fun readNote(json: File): String? {
        val text = runCatching { json.readText() }.getOrNull() ?: return null
        val head = text.substringBefore(GROUPS_KEY)
        return NOTE_PATTERN.find(head)?.groupValues?.get(1)?.let(ReportFormat::unquote)?.ifEmpty { null }
    }

    private fun slug(reason: String) =
        reason.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').take(32).ifEmpty { "snapshot" }

    private companion object {
        const val GROUPS_KEY = ",\"groups\":{"
        val NOTE_PATTERN = Regex(""","note":"((?:[^"\\]|\\.)*)"""")
        val STAMP: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS").withZone(ZoneOffset.UTC)
    }
}
