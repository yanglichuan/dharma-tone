package com.dharmatone.app.core.common

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Abstraction over system clock and calendar dates to keep domain logic deterministic in tests.
 */
interface TimeProvider {
    /** Current epoch timestamp in milliseconds. */
    fun currentTimeMillis(): Long

    /** Current local calendar date formatted as ISO `yyyy-MM-dd`. */
    fun todayDateKey(): String

    /** Resolves an offset relative to today formatted as ISO `yyyy-MM-dd`. */
    fun dateKeyDaysAgo(daysAgo: Int): String
}

/**
 * Production [TimeProvider] backed by `java.time` and system wall clock.
 */
class SystemTimeProvider : TimeProvider {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()

    override fun todayDateKey(): String = LocalDate.now().format(DATE_FORMATTER)

    override fun dateKeyDaysAgo(daysAgo: Int): String =
        LocalDate.now().minusDays(daysAgo.toLong()).format(DATE_FORMATTER)

    private companion object {
        val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    }
}
