package Abdullah.and.monalisa

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class AnniversaryCalculatorTest {

    @Test
    fun testToBanglaDigits() {
        assertEquals("০", AnniversaryCalculator.toBanglaDigits("0"))
        assertEquals("১", AnniversaryCalculator.toBanglaDigits("1"))
        assertEquals("১ বছর ২ মাস ৩ দিন", AnniversaryCalculator.toBanglaDigits("1 বছর 2 মাস 3 দিন"))
    }

    @Test
    fun testCalculateYMDDiff() {
        val wedding = LocalDate.of(2026, 5, 29)

        // Exact 1 year later
        val later1 = LocalDate.of(2027, 5, 29)
        val diff1 = AnniversaryCalculator.calculateYMDDiff(wedding, later1)
        assertEquals(1, diff1.years)
        assertEquals(0, diff1.months)
        assertEquals(0, diff1.days)

        // 1 year, 2 months, 15 days later -> 2027.08.13 is 1 year, 2 months, 15 days? Let's check:
        // 2026-05-29 to 2027-05-29 is 1 year.
        // 2027-05-29 to 2027-07-29 is 2 months.
        // 2027-07-29 to 2027-08-13 is 15 days (July has 31 days, so 29 to 31 is 2, plus 13 is 15). Correct!
        val later2 = LocalDate.of(2027, 8, 13)
        val diff2 = AnniversaryCalculator.calculateYMDDiff(wedding, later2)
        assertEquals(1, diff2.years)
        assertEquals(2, diff2.months)
        assertEquals(15, diff2.days)
    }

    @Test
    fun testCalculateMDDiff() {
        val wedding = LocalDate.of(2026, 5, 29)

        // 1 year and 2 months later should be 14 months
        val later = LocalDate.of(2027, 7, 29)
        val diff = AnniversaryCalculator.calculateMDDiff(wedding, later)
        assertEquals(14, diff.months)
        assertEquals(0, diff.days)

        // Negative months / Day boundary tests from code review
        // wedding: 2026-05-29, today: 2026-06-15 (17 days later)
        val today1 = LocalDate.of(2026, 6, 15)
        val diff1 = AnniversaryCalculator.calculateMDDiff(wedding, today1)
        assertEquals(0, diff1.months)
        assertEquals(17, diff1.days)

        // wedding: 2026-05-29, today: 2026-03-30 (countdown to next anniversary)
        // From 2026-03-30 to 2026-05-29:
        // March 30 to April 30 is 1 month. April 30 to May 29 is 29 days. Total: 1 month 29 days.
        val startCountdown = LocalDate.of(2026, 3, 30)
        val endCountdown = LocalDate.of(2026, 5, 29)
        val diffCountdown = AnniversaryCalculator.calculateMDDiff(startCountdown, endCountdown)
        assertEquals(1, diffCountdown.months)
        assertEquals(29, diffCountdown.days)
    }

    @Test
    fun testGetNextAnniversary() {
        val wedding = LocalDate.of(2026, 5, 29)

        // Before 2026 wedding: next is 2026.05.29
        val currentBefore = LocalDate.of(2026, 3, 1)
        assertEquals(LocalDate.of(2026, 5, 29), AnniversaryCalculator.getNextAnniversary(wedding, currentBefore))

        // After wedding but before 2027: next is 2027.05.29
        val currentAfter = LocalDate.of(2026, 6, 1)
        assertEquals(LocalDate.of(2027, 5, 29), AnniversaryCalculator.getNextAnniversary(wedding, currentAfter))
    }
}
