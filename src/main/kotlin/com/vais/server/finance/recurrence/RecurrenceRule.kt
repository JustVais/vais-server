package com.vais.server.finance.recurrence

import java.time.DayOfWeek

data class RecurrenceRule(
    val frequency: Frequency,
    val interval: Int = 1,
    val dayOfMonth: Int? = null,
    val daysOfWeek: List<DayOfWeek>? = null,
    val weekOfMonth: Int? = null,
    val dayOfWeek: DayOfWeek? = null,
    val monthOfYear: Int? = null,
    val maxOccurrences: Int? = null,
) {
    enum class Frequency { ONCE, DAILY, WEEKLY, MONTHLY, YEARLY }
}
