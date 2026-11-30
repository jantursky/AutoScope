package com.jantursky.autoscope.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReportNoteTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val snapshot = Snapshot(mapOf(Group.PHONE to listOf(Field.ok("Model", "Pixel \"7\"", "Build"))))

    private fun store() = ReportStore(tmp.root)

    @Test
    fun `report saved without a note has none, and an old json loads`() {
        val store = store()
        val saved = store.save(snapshot, "manual")
        assertNull(saved.note)
        assertNull(store.list().single().note)
        assertTrue(!saved.json.readText().contains("\"note\""))
    }

    @Test
    fun `note round trips through the json and survives a new store instance`() {
        val saved = store().save(snapshot, "manual")
        val noted = store().setNote(saved, "Mazda \"CX-5\", USB \\ é")
        assertEquals("Mazda \"CX-5\", USB \\ é", noted.note)
        assertEquals("Mazda \"CX-5\", USB \\ é", store().list().single().note)
    }

    @Test
    fun `setNote touches only the json and keeps the fields`() {
        val store = store()
        val saved = store.save(snapshot, "manual")
        val text = saved.text.readText()
        store.setNote(saved, "Car A")
        assertEquals(text, saved.text.readText())
        assertTrue(saved.json.readText().contains("\"label\":\"Model\",\"value\":\"Pixel \\\"7\\\"\""))
    }

    @Test
    fun `note is trimmed, cut to 60 characters and replaced on edit`() {
        val store = store()
        val saved = store.save(snapshot, "manual")
        assertEquals(NOTE_MAX_LENGTH, store.setNote(saved, "  " + "x".repeat(80)).note!!.length)
        assertEquals("second", store.setNote(saved, "second").note)
        assertEquals(1, Regex("\"note\"").findAll(saved.json.readText()).count())
    }

    @Test
    fun `blank note clears it`() {
        val store = store()
        val saved = store.save(snapshot, "manual")
        store.setNote(saved, "Car A")
        assertNull(store.setNote(saved, "   ").note)
        assertNull(store.list().single().note)
        assertTrue(!saved.json.readText().contains("\"note\""))
    }
}
