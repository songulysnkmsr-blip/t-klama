package com.countapp.sayac

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CounterEngineTest {

    @Test
    fun firstLaunchStartsAtZero() {
        val engine = CounterEngine(currentCount = 0L, activeMonth = "")
        val snap = engine.sync("2026-12")
        assertEquals(0L, snap.count)
        assertEquals("2026-12", snap.month)
        assertTrue(snap.changed)
    }

    @Test
    fun incrementsPersistWithinSameMonth() {
        val engine = CounterEngine(currentCount = 0L, activeMonth = "2026-12")
        assertEquals(1L, engine.increment("2026-12").count)
        assertEquals(2L, engine.increment("2026-12").count)
        assertEquals(3L, engine.increment("2026-12").count)

        val syncSameMonth = engine.sync("2026-12")
        assertEquals(3L, syncSameMonth.count)
        assertFalse(syncSameMonth.changed)
    }

    @Test
    fun resetsToZeroWhenNewMonthArrives() {
        val engine = CounterEngine(currentCount = 42L, activeMonth = "2026-12")
        val snap = engine.sync("2027-01")
        assertEquals(0L, snap.count)
        assertEquals("2027-01", snap.month)
        assertTrue(snap.changed)
    }

    @Test
    fun tapAfterMonthRolloverResetsThenCountsOne() {
        val engine = CounterEngine(currentCount = 99L, activeMonth = "2026-12")
        val snap = engine.increment("2027-01")
        assertEquals(1L, snap.count)
        assertEquals("2027-01", snap.month)
        assertTrue(snap.changed)
    }

    @Test
    fun resetsOnSameMonthInNextYear() {
        val engine = CounterEngine(currentCount = 15L, activeMonth = "2026-12")
        val snap = engine.sync("2027-12")
        assertEquals(0L, snap.count)
        assertEquals("2027-12", snap.month)
        assertTrue(snap.changed)
    }
}
