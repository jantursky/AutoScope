package com.jantursky.autoscope.phone

import com.jantursky.autoscope.core.Group

/** One line of a saved text report. [occurrence] tells apart lines that repeat a label inside a group. */
internal data class ParsedField(val group: String, val label: String, val occurrence: Int, val value: String)

/** A field that differs between two reports. [old] is null when added, [new] is null when removed. */
internal data class FieldChange(val group: String, val label: String, val old: String?, val new: String?)

private val HEADING = Regex("""== (.+) ==""")
private const val SOURCE_MARK = "  ["

/** Reads the text written by ReportFormat.text: "== Group ==" headings, then "label: value  [source]" lines. */
internal fun parseReportText(text: String): List<ParsedField> {
    val result = mutableListOf<ParsedField>()
    val seen = mutableMapOf<Pair<String, String>, Int>()
    var group: String? = null
    for (line in text.lineSequence()) {
        val heading = HEADING.matchEntire(line)
        if (heading != null) {
            group = heading.groupValues[1]
            continue
        }
        val current = group ?: continue
        val body = line.substringBeforeLast(SOURCE_MARK, line)
        val split = body.indexOf(": ")
        if (split < 0) continue
        val label = body.substring(0, split)
        val occurrence = seen.merge(current to label, 1, Int::plus)!! - 1
        result += ParsedField(current, label, occurrence, body.substring(split + 2))
    }
    return result
}

/** Added, removed and changed fields, groups in enum order, fields in report order (removed ones last). */
internal fun diffReports(older: String, newer: String): List<FieldChange> {
    val before = parseReportText(older)
    val after = parseReportText(newer)
    fun ParsedField.key() = Triple(group, label, occurrence)
    val oldByKey = before.associateBy { it.key() }
    val newKeys = after.map { it.key() }.toSet()
    val changes = after.mapNotNull { f ->
        val old = oldByKey[f.key()]
        if (old?.value == f.value) null else FieldChange(f.group, f.label, old?.value, f.value)
    } + before.filter { it.key() !in newKeys }.map { FieldChange(it.group, it.label, it.value, null) }
    val order = Group.entries.map { it.title }
    return changes.sortedBy { order.indexOf(it.group).let { i -> if (i < 0) order.size else i } }
}

/** Counts of each kind of difference between two reports. */
internal data class DiffSummary(val added: Int, val removed: Int, val changed: Int) {
    val total get() = added + removed + changed
}

internal fun summarise(changes: List<FieldChange>) = DiffSummary(
    added = changes.count { it.old == null },
    removed = changes.count { it.new == null },
    changed = changes.count { it.old != null && it.new != null },
)

/** The older of two saved reports first: it is the baseline whatever order the user ticked them in. */
internal fun <T> inTimeOrder(a: T, b: T, id: (T) -> String): Pair<T, T> {
    fun key(item: T) = reportInstant(id(item))?.toEpochMilli() ?: Long.MIN_VALUE
    val byTime = key(a).compareTo(key(b))
    val older = if (byTime != 0) byTime < 0 else id(a) <= id(b)
    return if (older) a to b else b to a
}

/** Plain text of a comparison for the share sheet: both names, the counts and every difference. */
internal fun comparisonText(olderName: String, newerName: String, changes: List<FieldChange>): String = buildString {
    appendLine("AutoScope comparison")
    appendLine("Older: $olderName")
    appendLine("Newer: $newerName")
    if (changes.isEmpty()) {
        appendLine()
        append("Nothing differs.")
        return@buildString
    }
    val summary = summarise(changes)
    appendLine("${summary.added} added, ${summary.removed} removed, ${summary.changed} changed")
    var group: String? = null
    for (change in changes) {
        if (change.group != group) {
            group = change.group
            appendLine()
            appendLine("== ${change.group} ==")
        }
        appendLine(
            when {
                change.old == null -> "${change.label}: added ${change.new}"
                change.new == null -> "${change.label}: removed (was ${change.old})"
                else -> "${change.label}: ${change.old} -> ${change.new}"
            },
        )
    }
}.trimEnd()
