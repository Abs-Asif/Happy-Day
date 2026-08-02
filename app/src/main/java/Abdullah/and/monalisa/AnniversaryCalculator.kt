package Abdullah.and.monalisa

import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

object AnniversaryCalculator {

    data class DateDiff(val years: Int, val months: Int, val days: Int)
    data class MonthDayDiff(val months: Int, val days: Int)

    data class EventInfo(
        val name: String,
        val originalDate: LocalDate,
        val isBirthday: Boolean,
        val personName: String = ""
    )

    data class SortedEvent(
        val info: EventInfo,
        val nextOccurrence: LocalDate,
        val daysRemaining: Long
    )

    val trackedEvents = listOf(
        EventInfo("মোনালিসার জন্মদিন", LocalDate.of(2008, 7, 5), isBirthday = true, personName = "মোনালিসা"),
        EventInfo("আসিফের জন্মদিন", LocalDate.of(2003, 2, 18), isBirthday = true, personName = "আসিফ"),
        EventInfo("মোনালিসা ও আসিফের বিবাহবার্ষিকী", LocalDate.of(2026, 5, 29), isBirthday = false)
    )

    /**
     * Calculates the difference in years, months, and days between start and end.
     * Guaranteed to match standard calendar logic.
     */
    fun calculateYMDDiff(start: LocalDate, end: LocalDate): DateDiff {
        if (end.isBefore(start)) return DateDiff(0, 0, 0)
        val period = Period.between(start, end)
        return DateDiff(period.years, period.months, period.days)
    }

    /**
     * Calculates the difference in only months and days between start and end.
     * For example, 1 year 2 months and 5 days becomes 14 months and 5 days.
     */
    fun calculateMDDiff(start: LocalDate, end: LocalDate): MonthDayDiff {
        if (end.isBefore(start)) return MonthDayDiff(0, 0)
        val period = Period.between(start, end)
        val months = period.years * 12 + period.months
        return MonthDayDiff(months, period.days)
    }

    /**
     * Finds the next anniversary/occurrence date (either today or in the future).
     * If start is in the future, the next occurrence is start itself.
     */
    fun getNextOccurrence(start: LocalDate, current: LocalDate): LocalDate {
        if (current.isBefore(start)) {
            return start
        }
        var next = start.withYear(current.year)
        if (next.isBefore(current)) {
            next = next.plusYears(1)
        }
        return next
    }

    /**
     * Finds the next anniversary date (either today or in the future).
     */
    fun getNextAnniversary(start: LocalDate, current: LocalDate): LocalDate {
        var anniv = start.withYear(current.year)
        if (anniv.isBefore(current)) {
            anniv = anniv.plusYears(1)
        }
        return anniv
    }

    fun getSortedEvents(today: LocalDate): List<SortedEvent> {
        return trackedEvents.map { event ->
            val nextOccurrence = getNextOccurrence(event.originalDate, today)
            val daysRemaining = ChronoUnit.DAYS.between(today, nextOccurrence)
            SortedEvent(event, nextOccurrence, daysRemaining)
        }.sortedBy { it.daysRemaining }
    }

    fun toBanglaDigits(input: String): String {
        val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val builder = StringBuilder()
        for (ch in input) {
            if (ch in '0'..'9') {
                builder.append(banglaDigits[ch - '0'])
            } else {
                builder.append(ch)
            }
        }
        return builder.toString()
    }
}
