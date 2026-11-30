package com.jantursky.autoscope.core

import java.time.Instant

/** Renders a [Snapshot] as plain text or JSON. Pure functions, no Android types. */
object ReportFormat {

    fun text(snapshot: Snapshot, capturedAtMillis: Long, reason: String): String = buildString {
        appendLine("AutoScope report")
        appendLine("Captured: ${Instant.ofEpochMilli(capturedAtMillis)}")
        appendLine("Reason: $reason")
        for (group in Group.entries) {
            val fields = snapshot.fields(group)
            if (fields.isEmpty()) continue
            appendLine()
            appendLine("== ${group.title} ==")
            fields.forEach { appendLine(it.line()) }
        }
    }

    fun json(snapshot: Snapshot, capturedAtMillis: Long, reason: String): String = buildString {
        append("{\"app\":\"AutoScope\",\"capturedAt\":").append(quote(Instant.ofEpochMilli(capturedAtMillis).toString()))
        append(",\"capturedAtMillis\":").append(capturedAtMillis)
        append(",\"reason\":").append(quote(reason))
        append(",\"groups\":{")
        Group.entries.filter { snapshot.fields(it).isNotEmpty() }.forEachIndexed { gi, group ->
            if (gi > 0) append(',')
            append(quote(group.name)).append(":[")
            snapshot.fields(group).forEachIndexed { fi, f ->
                if (fi > 0) append(',')
                append("{\"label\":").append(quote(f.label))
                append(",\"value\":").append(f.value?.let(::quote) ?: "null")
                append(",\"source\":").append(quote(f.source))
                append(",\"status\":").append(quote(f.status.name))
                append(",\"reason\":").append(f.reason?.let(::quote) ?: "null")
                append('}')
            }
            append(']')
        }
        append("}}")
    }

    internal fun quote(s: String): String = buildString(s.length + 2) {
        append('"')
        for (c in s) {
            when {
                c == '"' -> append("\\\"")
                c == '\\' -> append("\\\\")
                c == '\n' -> append("\\n")
                c == '\r' -> append("\\r")
                c == '\t' -> append("\\t")
                c < ' ' -> append("\\u%04x".format(c.code))
                else -> append(c)
            }
        }
        append('"')
    }

    /** Reverses [quote] for the body of a JSON string (without the surrounding quotes). */
    internal fun unquote(s: String): String = buildString(s.length) {
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c != '\\' || i + 1 >= s.length) {
                append(c)
                i++
                continue
            }
            when (val e = s[i + 1]) {
                'n' -> append('\n')
                'r' -> append('\r')
                't' -> append('\t')
                'u' -> {
                    val code = s.substring(i + 2, minOf(i + 6, s.length)).toIntOrNull(16)
                    if (code != null) append(code.toChar()) else append("\\u")
                    i += if (code != null) 4 else 0
                }
                else -> append(e)
            }
            i += 2
        }
    }
}
