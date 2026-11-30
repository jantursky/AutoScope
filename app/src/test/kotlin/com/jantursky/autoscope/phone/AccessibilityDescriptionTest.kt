package com.jantursky.autoscope.phone

import org.junit.Assert.assertEquals
import org.junit.Test

class AccessibilityDescriptionTest {
    private fun row(style: StatusStyle, value: String = "12", reason: String? = null) =
        RowModel("0:Speed", "Speed", value, reason, style)

    @Test fun okRowReadsLabelAndValue() {
        assertEquals("Speed, 12", describeRow(row(StatusStyle.NONE), null))
    }

    @Test fun warningRowCarriesStatusWordAndReason() {
        assertEquals(
            "Speed, -, Permission missing, grant car permissions",
            describeRow(row(StatusStyle.WARNING, "-", "grant car permissions"), "Permission missing"),
        )
    }

    @Test fun calmRowReadsReasonAsValueWithoutStatus() {
        assertEquals("Speed, No car session", describeRow(row(StatusStyle.CALM, "-", NO_CAR_SESSION), "Unavailable"))
    }

    @Test fun tabNamesBadgeOnlyWhenAboveZero() {
        val withProblems = { title: String, n: Int -> "$title, $n unavailable" }
        assertEquals("Hardware", describeTab(TabModel(TabId.Help, "Hardware", 0), withProblems))
        assertEquals("Hardware, 2 unavailable", describeTab(TabModel(TabId.Help, "Hardware", 2), withProblems))
    }

    @Test fun previewSumsUpSizesAndAreas() {
        val ready = ScreenPreview.Ready(1280, 720, 160, 1280, 720, Fractions(0f, 0f, 0.5f, 1f), null)
        assertEquals(
            "1280 x 720 px, 1280 x 720 dp, 160 dpi, visible area 50% wide by 100% high of the display",
            describePreview(ready),
        )
        assertEquals("No car session", describePreview(ScreenPreview.Empty("No car session")))
    }

    @Test fun timelineNamesLatestState() {
        val empty = ConnectionTimeline(emptyList(), emptyList())
        assertEquals("No connection changes yet", describeTimeline(empty))
        val one = ConnectionTimeline(listOf(TimelineRow("12:00:01", "Projection", "now")), emptyList())
        assertEquals("1 connection change, latest Projection since 12:00:01", describeTimeline(one))
    }
}
