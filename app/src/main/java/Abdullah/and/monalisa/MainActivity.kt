package Abdullah.and.monalisa

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class MainActivity : AppCompatActivity() {

    private lateinit var tvMarriedYMD: TextView
    private lateinit var tvMarriedMD: TextView
    private lateinit var tvMarriedDays: TextView
    private lateinit var tvCountdownMD: TextView
    private lateinit var tvCountdownDays: TextView

    private val weddingDate = LocalDate.of(2026, 5, 29)
    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateCounters()
            handler.postDelayed(this, 10000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvMarriedYMD = findViewById(R.id.tvMarriedYMD)
        tvMarriedMD = findViewById(R.id.tvMarriedMD)
        tvMarriedDays = findViewById(R.id.tvMarriedDays)
        tvCountdownMD = findViewById(R.id.tvCountdownMD)
        tvCountdownDays = findViewById(R.id.tvCountdownDays)
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }

    fun updateCounters() {
        val today = LocalDate.now()
        updateCountersForDate(today)
    }

    fun updateCountersForDate(today: LocalDate) {
        // --- 1. Married Days / Time Since Wedding ---
        if (today.isBefore(weddingDate)) {
            // Wedding has not happened yet
            tvMarriedYMD.text = AnniversaryCalculator.toBanglaDigits("০ বছর ০ মাস ০ দিন")
            tvMarriedMD.text = AnniversaryCalculator.toBanglaDigits("০ মাস ০ দিন")
            tvMarriedDays.text = AnniversaryCalculator.toBanglaDigits("০ দিন")
        } else {
            // Precise calculations
            // Years, Months, Days
            val diffYMD = AnniversaryCalculator.calculateYMDDiff(weddingDate, today)
            tvMarriedYMD.text = formatYMD(diffYMD.years, diffYMD.months, diffYMD.days)

            // Only Months and Days
            val diffMD = AnniversaryCalculator.calculateMDDiff(weddingDate, today)
            tvMarriedMD.text = formatMD(diffMD.months, diffMD.days)

            // Only Days
            val totalDays = ChronoUnit.DAYS.between(weddingDate, today)
            tvMarriedDays.text = formatDays(totalDays)
        }

        // --- 2. Countdown to Next Anniversary ---
        val nextAnniversary = AnniversaryCalculator.getNextAnniversary(weddingDate, today)
        if (today.isEqual(nextAnniversary)) {
            // Today is the anniversary!
            tvCountdownMD.text = AnniversaryCalculator.toBanglaDigits("০ মাস ০ দিন (শুভ বিবাহবার্ষিকী!)")
            tvCountdownDays.text = AnniversaryCalculator.toBanglaDigits("০ দিন (শুভ বিবাহবার্ষিকী!)")
        } else {
            // Precise calculations for countdown
            // Months and Days until next anniversary
            val diffAnnivMD = AnniversaryCalculator.calculateMDDiff(today, nextAnniversary)
            tvCountdownMD.text = formatMD(diffAnnivMD.months, diffAnnivMD.days)

            // Only Days until next anniversary
            val totalDaysAnniv = ChronoUnit.DAYS.between(today, nextAnniversary)
            tvCountdownDays.text = formatDays(totalDaysAnniv)
        }
    }

    // Formatting functions with Bangla words and Bangla digits
    private fun formatYMD(years: Int, months: Int, days: Int): String {
        return AnniversaryCalculator.toBanglaDigits("$years বছর $months মাস $days দিন")
    }

    private fun formatMD(months: Int, days: Int): String {
        return AnniversaryCalculator.toBanglaDigits("$months মাস $days দিন")
    }

    private fun formatDays(days: Long): String {
        return AnniversaryCalculator.toBanglaDigits("$days দিন")
    }
}
