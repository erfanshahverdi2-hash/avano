package com.avano.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteNamesTest {

    @Test
    fun `A440 maps to A octave 4`() {
        val n = NoteNames.nearest(440.0)!!
        assertEquals("A", n.name)
        assertEquals(4, n.octave)
        assertEquals(0, n.centsOff)
    }

    @Test
    fun `inTune respects tolerance`() {
        assertTrue(NoteNames.inTune(440.0, 440.0, 40))
        // ~100 cents away (about a semitone) should be out of a 40-cent window
        assertFalse(NoteNames.inTune(466.16, 440.0, 40))
    }
}
