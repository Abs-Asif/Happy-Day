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
        val bday = LocalDate.of(2008, 7, 5)

        // Today is before the birthday in the current year
        val before = LocalDate.of(2024, 5, 1)
        assertEquals(LocalDate.of(2024, 7, 5), AnniversaryCalculator.getNextOccurrence(bday, before))

        // Today is exactly on the birthday
        val onDay = LocalDate.of(2024, 7, 5)
        assertEquals(LocalDate.of(2024, 7, 5), AnniversaryCalculator.getNextOccurrence(bday, onDay))

        // Today is after the birthday in the current year
        val after = LocalDate.of(2024, 8, 1)
        assertEquals(LocalDate.of(2025, 7, 5), AnniversaryCalculator.getNextOccurrence(bday, after))

        // Event in the future (wedding 2026-05-29) tested from 2024-05-01 should be 2026-05-29
        val wedding = LocalDate.of(2026, 5, 29)
        assertEquals(LocalDate.of(2026, 5, 29), AnniversaryCalculator.getNextOccurrence(wedding, before))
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

        // 1 year, 2 months, 15 days later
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

        val today1 = LocalDate.of(2026, 6, 15)
        val diff1 = AnniversaryCalculator.calculateMDDiff(wedding, today1)
        assertEquals(0, diff1.months)
        assertEquals(17, diff1.days)
    }

    @Test
    fun testEventSortingOrder() {
        // Today is 2024-06-01
        // Event 1: মোনালিসার জন্মদিন (05 July 2008) -> Next occurrence: 2024-07-05 (34 days)
        // Event 2: আসিফের জন্মদিন (18 February 2003) -> Next occurrence: 2025-02-18 (262 days)
        // Event 3: মোনালিসা ও আসিফের বিবাহবার্ষিকী (29 May 2026) -> Next occurrence: 2026-05-29 (727 days)
        val today = LocalDate.of(2024, 6, 1)

        val sorted = AnniversaryCalculator.getSortedEvents(today)

        assertEquals(3, sorted.size)
        // Top event should be মোনালিসার জন্মদিন
        assertEquals("মোনালিসার জন্মদিন", sorted[0].info.name)
        // Second should be আসিফের জন্মদিন
        assertEquals("আসিফের জন্মদিন", sorted[1].info.name)
        // Third should be বিবাহবার্ষিকী
        assertEquals("মোনালিসা ও আসিফের বিবাহবার্ষিকী", sorted[2].info.name)

        // Verify days remaining calculations
        assertTrue(sorted[0].daysRemaining < sorted[1].daysRemaining)
        assertTrue(sorted[1].daysRemaining < sorted[2].daysRemaining)
    }
}
