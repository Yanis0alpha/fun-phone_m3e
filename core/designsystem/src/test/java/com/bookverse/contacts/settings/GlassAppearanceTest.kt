package com.bookverse.contacts.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassAppearanceTest {
    @Test
    fun defaultTintsMatchWithoutCouplingTheControls() {
        val defaults = GlassAppearance()
        assertEquals(0.6f, defaults.surfaceAlpha, 0f)
        assertEquals(0.6f, defaults.cardAlpha, 0f)
        assertTrue(defaults.blurCards)
        val changed = defaults.copy(surfacePercent = 35, cardPercent = 90, blurCards = false)
        assertEquals(0.35f, changed.surfaceAlpha, 0f)
        assertEquals(0.9f, changed.cardAlpha, 0f)
        assertEquals(changed.cardAlpha, changed.copy(blurCards = true).cardAlpha, 0f)
    }

    @Test
    fun sliderStopsAndPersistedValuesShareTheSameFivePercentGrid() {
        val stops = (30..95 step 5).toList()
        assertEquals(stops.size - 2, GlassAppearance.SliderSteps)
        assertEquals(stops, (30..95).map(GlassAppearance::normalize).distinct())
        assertEquals(30, GlassAppearance.normalize(Int.MIN_VALUE))
        assertEquals(95, GlassAppearance.normalize(Int.MAX_VALUE))
        assertEquals(60, GlassAppearance.normalize(62))
        assertEquals(65, GlassAppearance.normalize(63))
        stops.forEach { assertEquals(it, GlassAppearance.normalize(it)) }
    }
}
