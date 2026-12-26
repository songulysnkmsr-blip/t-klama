package com.countapp.sayac

class CounterEngine(
    private var currentCount: Long,
    private var activeMonth: String
) {
    data class Snapshot(
        val count: Long,
        val month: String,
        val changed: Boolean
    )

    fun sync(nowMonth: String): Snapshot {
        if (activeMonth != nowMonth) {
            activeMonth = nowMonth
            currentCount = 0L
            return Snapshot(currentCount, activeMonth, changed = true)
        }
        return Snapshot(currentCount, activeMonth, changed = false)
    }

    fun increment(nowMonth: String): Snapshot {
        if (activeMonth != nowMonth) {
            activeMonth = nowMonth
            currentCount = 0L
        }
        currentCount += 1L
        return Snapshot(currentCount, activeMonth, changed = true)
    }
}
