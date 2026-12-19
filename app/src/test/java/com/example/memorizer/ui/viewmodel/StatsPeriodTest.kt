package com.example.memorizer.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsPeriodTest {

    @Test
    fun everyPreset_fitsServerLimitOf366Days() {
        StatsPeriod.values().forEach {
            assertTrue("${it.name} превышает лимит сервера", it.days <= 366)
        }
    }

    @Test
    fun presetsAreOrderedFromShortestToLongest() {
        assertEquals(
            listOf(7, 30, 90, 365),
            StatsPeriod.values().map { it.days }
        )
    }
}
