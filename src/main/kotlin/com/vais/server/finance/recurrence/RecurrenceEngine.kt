package com.vais.server.finance.recurrence

import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Component
class RecurrenceEngine {

    fun nextOccurrence(rule: RecurrenceRule, after: LocalDate): LocalDate? = when (rule.frequency) {
        RecurrenceRule.Frequency.ONCE -> null
        RecurrenceRule.Frequency.DAILY -> after.plusDays(rule.interval.toLong())
        RecurrenceRule.Frequency.WEEKLY -> nextWeekly(rule, after)
        RecurrenceRule.Frequency.MONTHLY -> nextMonthly(rule, after)
        RecurrenceRule.Frequency.YEARLY -> nextYearly(rule, after)
    }

    fun occurrencesBetween(rule: RecurrenceRule, startDate: LocalDate, from: LocalDate, to: LocalDate): List<LocalDate> {
        if (rule.frequency == RecurrenceRule.Frequency.ONCE) {
            return if (startDate in from..to) listOf(startDate) else emptyList()
        }

        val result = mutableListOf<LocalDate>()
        var current = startDate
        var count = 0

        while (current <= to) {
            if (current >= from) result.add(current)
            if (rule.maxOccurrences != null && count >= rule.maxOccurrences - 1) break
            current = nextOccurrence(rule, current) ?: break
            count++
        }

        return result
    }

    private fun nextWeekly(rule: RecurrenceRule, after: LocalDate): LocalDate {
        val days = rule.daysOfWeek?.sortedBy { it.value } ?: listOf(after.dayOfWeek)
        val nextInWeek = days.firstOrNull { it.value > after.dayOfWeek.value }
        return if (nextInWeek != null) {
            after.with(TemporalAdjusters.next(nextInWeek))
        } else {
            after.plusWeeks(rule.interval.toLong())
                .with(TemporalAdjusters.nextOrSame(days.first()))
        }
    }

    private fun nextMonthly(rule: RecurrenceRule, after: LocalDate): LocalDate = when {
        rule.weekOfMonth != null && rule.dayOfWeek != null -> nextMonthlyByWeekday(rule, after)
        rule.dayOfMonth != null -> nextMonthlyByDay(rule, after)
        else -> after.plusMonths(rule.interval.toLong())
    }

    private fun nextMonthlyByDay(rule: RecurrenceRule, after: LocalDate): LocalDate {
        fun resolve(base: LocalDate): LocalDate = if (rule.dayOfMonth == -1) {
            base.with(TemporalAdjusters.lastDayOfMonth())
        } else {
            base.withDayOfMonth(minOf(rule.dayOfMonth!!, base.lengthOfMonth()))
        }

        var candidate = resolve(after)
        if (!candidate.isAfter(after)) {
            candidate = resolve(after.plusMonths(rule.interval.toLong()).withDayOfMonth(1))
        }
        return candidate
    }

    private fun nextMonthlyByWeekday(rule: RecurrenceRule, after: LocalDate): LocalDate {
        fun resolve(base: LocalDate): LocalDate = if (rule.weekOfMonth == -1) {
            base.with(TemporalAdjusters.lastInMonth(rule.dayOfWeek!!))
        } else {
            base.with(TemporalAdjusters.dayOfWeekInMonth(rule.weekOfMonth!!, rule.dayOfWeek!!))
        }

        var candidate = resolve(after.withDayOfMonth(1))
        if (!candidate.isAfter(after)) {
            candidate = resolve(after.plusMonths(rule.interval.toLong()).withDayOfMonth(1))
        }
        return candidate
    }

    private fun nextYearly(rule: RecurrenceRule, after: LocalDate): LocalDate {
        val month = rule.monthOfYear ?: after.monthValue

        fun resolve(year: Int): LocalDate {
            val day = rule.dayOfMonth ?: after.dayOfMonth
            val maxDay = LocalDate.of(year, month, 1).lengthOfMonth()
            return LocalDate.of(year, month, minOf(day, maxDay))
        }

        val candidate = resolve(after.year)
        return if (candidate.isAfter(after)) candidate else resolve(after.year + rule.interval)
    }
}
