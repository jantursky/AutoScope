package com.jantursky.autoscope.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ReportEscapeTest {
    @Test
    fun `unquote decodes newline, return, tab and unicode escapes`() {
        assertEquals("a\nb\rc\tdé", ReportFormat.unquote("a\\nb\\rc\\td\\u00e9"))
    }

    @Test
    fun `unquote keeps a malformed unicode escape and a trailing backslash`() {
        assertEquals("\\uZZ", ReportFormat.unquote("\\uZZ"))
        assertEquals("x\\", ReportFormat.unquote("x\\"))
    }

    @Test
    fun `unquote drops the backslash of an unknown escape`() {
        assertEquals("\"q\\", ReportFormat.unquote("\\\"q\\\\"))
    }

    @Test
    fun `row text of a status without a reason is the status name`() {
        val field = Field("Speed", null, "API", Status.UNAVAILABLE)
        assertEquals(Status.UNAVAILABLE.toString(), field.rowText())
    }
}
