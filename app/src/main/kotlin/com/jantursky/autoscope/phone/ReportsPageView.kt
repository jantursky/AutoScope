package com.jantursky.autoscope.phone

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import com.jantursky.autoscope.R
import com.jantursky.autoscope.core.SavedReport
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * The Reports tab: a hint with "Compare" and "Delete all" above the saved reports. Tap shares a report,
 * long-press opens its menu (note, delete). "Compare" turns the list into a pick-two list and then shows
 * the differences between the two, older one as baseline.
 */
internal class ReportsPageView(
    context: Context,
    private val onShare: (SavedReport) -> Unit,
    private val onMenu: (SavedReport) -> Unit,
    private val onDeleteAll: () -> Unit,
    private val onShareComparison: (subject: String, text: String) -> Unit,
) : LinearLayout(context) {
    private val topBar = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(context.dp(8), 0, 0, 0)
    }
    private val list = context.card()
    private val comparison = LinearLayout(context).apply { orientation = VERTICAL; visibility = GONE }
    private var reports = emptyList<SavedReport>()
    private var selecting = false
    private val picked = linkedSetOf<String>()

    init {
        orientation = VERTICAL
        addView(topBar)
        addView(list)
        addView(comparison)
    }

    fun bind(reports: List<SavedReport>) {
        this.reports = reports
        picked.retainAll(reports.map { it.id }.toSet())
        if (reports.size < 2) selecting = false
        showList()
    }

    private fun showList() {
        comparison.visibility = GONE
        list.visibility = VISIBLE
        topBar.visibility = if (reports.isEmpty()) GONE else VISIBLE
        topBar.removeAllViews()
        list.removeAllViews()
        if (reports.isEmpty()) {
            list.addView(emptyText(R.string.no_saved_reports))
            return
        }
        val hint = context.label(12f, R.color.text_tertiary)
        if (selecting) hint.text = context.getString(R.string.compare_selected, picked.size) else hint.setText(R.string.reports_hint)
        topBar.addView(hint, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (selecting) {
            topBar.addView(pillButton(R.string.cancel, null) { selecting = false; picked.clear(); showList() }, barParams())
            topBar.addView(
                pillButton(R.string.compare, null) { compare() }.apply { isEnabled = picked.size == 2; alpha = if (isEnabled) 1f else 0.4f },
                barParams(),
            )
        } else {
            if (reports.size >= 2) topBar.addView(pillButton(R.string.compare, null) { selecting = true; showList() }, barParams())
            topBar.addView(pillButton(R.string.delete_all, null) { onDeleteAll() }, barParams())
        }
        val now = Instant.now()
        if (reports.size < 2) list.addView(emptyText(R.string.compare_need_two_reports, small = true))
        reports.forEachIndexed { index, report ->
            if (index > 0 || reports.size < 2) list.addView(context.divider())
            list.addView(row(report, labelOf(report, now)), LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
    }

    private fun labelOf(report: SavedReport, now: Instant) =
        savedReportLabel(report.id, now, ZoneId.systemDefault(), Locale.getDefault(), report.note)

    private fun barParams() = LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, context.dp(48))

    private fun emptyText(text: Int, small: Boolean = false) = context.label(13f, R.color.text_tertiary).apply {
        setText(text)
        gravity = Gravity.CENTER
        val pad = if (small) 12 else 24
        setPadding(context.dp(16), context.dp(pad), context.dp(16), context.dp(pad))
    }

    private fun compare() {
        val (older, newer) = inTimeOrder(reports.first { it.id == picked.first() }, reports.first { it.id == picked.last() }) { it.id }
        showComparison(older, newer)
    }

    private fun showComparison(older: SavedReport, newer: SavedReport) {
        val now = Instant.now()
        val olderName = labelOf(older, now).name.resolve(context)
        val newerName = labelOf(newer, now).name.resolve(context)
        val changes = diffReports(readText(older), readText(newer))
        list.visibility = GONE
        topBar.visibility = GONE
        comparison.removeAllViews()
        comparison.visibility = VISIBLE
        val bar = LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(context.dp(8), 0, 0, 0)
            addView(
                context.label(13f, R.color.text_secondary, bold = true).apply {
                    text = context.getString(R.string.compare_vs, olderName, newerName)
                },
                LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
            )
            addView(pillButton(R.string.share, R.drawable.ic_share) { onShareComparison("$olderName vs $newerName", comparisonText(olderName, newerName, changes)) }, barParams())
            addView(pillButton(R.string.compare_back, null) { showList() }, barParams())
        }
        comparison.addView(bar)
        val summary = summarise(changes)
        comparison.addView(
            context.label(12f, R.color.text_tertiary).apply {
                text = context.getString(R.string.compare_summary, summary.added, summary.removed, summary.changed)
                setPadding(context.dp(8), 0, context.dp(8), context.dp(8))
            },
        )
        comparison.addView(
            if (changes.isEmpty()) context.card().apply { addView(emptyText(R.string.compare_none)) }
            else context.changesCard(readText(older) to readText(newer)),
        )
    }

    private fun readText(report: SavedReport) = runCatching { report.text.readText() }.getOrDefault("")

    private fun row(report: SavedReport, text: SavedReportLabel) = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = context.dp(56)
        val box = CheckBox(context).apply {
            isChecked = report.id in picked
            isClickable = false
            isFocusable = false
            importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        if (selecting) addView(box, LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        val titles = LinearLayout(context).apply {
            orientation = VERTICAL
            addView(context.label(14f, R.color.text_primary).apply { this.text = text.title.resolve(context) })
            text.note?.let { addView(context.label(13f, R.color.accent).apply { this.text = it }) }
            text.whenText?.let { addView(context.label(12f, R.color.text_secondary).apply { this.text = it.resolve(context) }) }
        }
        addView(titles, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { topMargin = context.dp(8); bottomMargin = context.dp(8) })
        if (!selecting) {
            addView(
                pillButton(R.string.share, R.drawable.ic_share) { onShare(report) }.apply {
                    // The row already shares on tap and opens its menu on long press; one stop per report for screen readers.
                    importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
                    // A clickable child would swallow the long press that belongs to the row.
                    setOnLongClickListener { onMenu(report); true }
                },
                LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, context.dp(48)),
            )
        }
        tappable(R.drawable.tab_ripple) {
            if (!selecting) return@tappable onShare(report)
            if (!picked.remove(report.id)) {
                if (picked.size == 2) picked.remove(picked.first())
                picked.add(report.id)
            }
            showList()
        }
        setOnLongClickListener { onMenu(report); true }
        contentDescription = listOfNotNull(text.title.resolve(context), text.note, text.whenText?.resolve(context)).joinToString(", ")
        isScreenReaderFocusable = true
        if (selecting) {
            accessibilityDelegate = object : AccessibilityDelegate() {
                override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                    super.onInitializeAccessibilityNodeInfo(host, info)
                    info.isCheckable = true
                    info.isChecked = report.id in picked
                }
            }
        }
        // After tappable(): setting a background resets the padding to the drawable's own.
        setPadding(context.dp(if (selecting) 8 else 16), 0, context.dp(8), 0)
    }

    private fun pillButton(label: Int, icon: Int?, onClick: () -> Unit): TextView = TextView(context).apply {
        setText(label)
        minWidth = context.dp(48)
        minHeight = context.dp(48)
        textSize = 13f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        setTextColor(context.color(R.color.accent))
        gravity = Gravity.CENTER_VERTICAL
        compoundDrawablePadding = context.dp(6)
        setCompoundDrawablesRelativeWithIntrinsicBounds(icon ?: 0, 0, 0, 0)
        tappable(R.drawable.pill_tonal, onClick)
        // After tappable(): setting a background resets the padding to the drawable's own.
        setPadding(context.dp(12), 0, context.dp(14), 0)
    }
}
