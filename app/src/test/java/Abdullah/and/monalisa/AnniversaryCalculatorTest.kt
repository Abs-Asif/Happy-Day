package Abdullah.and.monalisa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
    fun testGetNextOccurrence() {
        val bday = LocalDate.of(2009, 9, 20)

        // Today is before the birthday in the current year
        val before = LocalDate.of(2024, 5, 1)
        assertEquals(LocalDate.of(2024, 9, 20), AnniversaryCalculator.getNextOccurrence(bday, before))

        // Today is exactly on the birthday
        val onDay = LocalDate.of(2024, 9, 20)
        assertEquals(LocalDate.of(2024, 9, 20), AnniversaryCalculator.getNextOccurrence(bday, onDay))

        // Today is after the birthday in the current year
        val after = LocalDate.of(2024, 10, 1)
        assertEquals(LocalDate.of(2025, 9, 20), AnniversaryCalculator.getNextOccurrence(bday, after))

        // Event in the future (wedding 2026-01-09) tested from 2024-05-01 should be 2026-01-09
        val wedding = LocalDate.of(2026, 1, 9)
        assertEquals(LocalDate.of(2026, 1, 9), AnniversaryCalculator.getNextOccurrence(wedding, before))
    }

    @Test
    fun testCalculateYMDDiff() {
        val wedding = LocalDate.of(2026, 1, 9)

        // Exact 1 year later
        val later1 = LocalDate.of(2027, 1, 9)
        val diff1 = AnniversaryCalculator.calculateYMDDiff(wedding, later1)
        assertEquals(1, diff1.years)
        assertEquals(0, diff1.months)
        assertEquals(0, diff1.days)

        // 1 year, 2 months, 15 days later
        val later2 = LocalDate.of(2027, 3, 24)
        val diff2 = AnniversaryCalculator.calculateYMDDiff(wedding, later2)
        assertEquals(1, diff2.years)
        assertEquals(2, diff2.months)
        assertEquals(15, diff2.days)
    }

    @Test
    fun testCalculateMDDiff() {
        val wedding = LocalDate.of(2026, 1, 9)

        // 1 year and 2 months later should be 14 months
        val later = LocalDate.of(2027, 3, 9)
        val diff = AnniversaryCalculator.calculateMDDiff(wedding, later)
        assertEquals(14, diff.months)
        assertEquals(0, diff.days)

        val today1 = LocalDate.of(2026, 1, 26)
        val diff1 = AnniversaryCalculator.calculateMDDiff(wedding, today1)
        assertEquals(0, diff1.months)
        assertEquals(17, diff1.days)
    }

    @Test
    fun testEventSortingOrder() {
        // Today is 2024-06-01
        // Event 1: মনিকার জন্মদিন (20 September 2009) -> Next occurrence: 2024-09-20 (111 days)
        // Event 2: আতিকের জন্মদিন (07 November 2001) -> Next occurrence: 2024-11-07 (159 days)
        // Event 3: আতিক ও মনিকার বিবাহবার্ষিকী (09 January 2026) -> Next occurrence: 2026-01-09 (587 days)
        val today = LocalDate.of(2024, 6, 1)

        val sorted = AnniversaryCalculator.getSortedEvents(today)

        assertEquals(3, sorted.size)
        // Top event should be মনিকার জন্মদিন
        assertEquals("মনিকার জন্মদিন", sorted[0].info.name)
        // Second should be আতিকের জন্মদিন
        assertEquals("আতিকের জন্মদিন", sorted[1].info.name)
        // Third should be বিবাহবার্ষিকী
        assertEquals("আতিক ও মনিকার বিবাহবার্ষিকী", sorted[2].info.name)

        // Verify days remaining calculations
        assertTrue(sorted[0].daysRemaining < sorted[1].daysRemaining)
        assertTrue(sorted[1].daysRemaining < sorted[2].daysRemaining)
    }
}
