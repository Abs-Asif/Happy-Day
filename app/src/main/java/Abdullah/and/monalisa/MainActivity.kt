package Abdullah.and.monalisa

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.animation.Keyframe
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import com.google.android.material.card.MaterialCardView
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    // UI elements for Card 1 (Top / Next)
    private lateinit var card1: MaterialCardView
    private lateinit var ivIcon1: ImageView
    private lateinit var tvTitle1: TextView
    private lateinit var tvCountdownMD1: TextView
    private lateinit var tvCountdownDays1: TextView
    private lateinit var tvAgeOrDuration1: TextView

    // UI elements for Card 2 (Middle)
    private lateinit var card2: MaterialCardView
    private lateinit var ivIcon2: ImageView
    private lateinit var tvTitle2: TextView
    private lateinit var tvCountdownMD2: TextView
    private lateinit var tvCountdownDays2: TextView
    private lateinit var tvAgeOrDuration2: TextView

    // UI elements for Card 3 (Bottom)
    private lateinit var card3: MaterialCardView
    private lateinit var ivIcon3: ImageView
    private lateinit var tvTitle3: TextView
    private lateinit var tvCountdownMD3: TextView
    private lateinit var tvCountdownDays3: TextView
    private lateinit var tvAgeOrDuration3: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateUI()
            handler.postDelayed(this, 10000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        card1 = findViewById(R.id.card1)
        ivIcon1 = findViewById(R.id.ivIcon1)
        tvTitle1 = findViewById(R.id.tvTitle1)
        tvCountdownMD1 = findViewById(R.id.tvCountdownMD1)
        tvCountdownDays1 = findViewById(R.id.tvCountdownDays1)
        tvAgeOrDuration1 = findViewById(R.id.tvAgeOrDuration1)

        card2 = findViewById(R.id.card2)
        ivIcon2 = findViewById(R.id.ivIcon2)
        tvTitle2 = findViewById(R.id.tvTitle2)
        tvCountdownMD2 = findViewById(R.id.tvCountdownMD2)
        tvCountdownDays2 = findViewById(R.id.tvCountdownDays2)
        tvAgeOrDuration2 = findViewById(R.id.tvAgeOrDuration2)

        card3 = findViewById(R.id.card3)
        ivIcon3 = findViewById(R.id.ivIcon3)
        tvTitle3 = findViewById(R.id.tvTitle3)
        tvCountdownMD3 = findViewById(R.id.tvCountdownMD3)
        tvCountdownDays3 = findViewById(R.id.tvCountdownDays3)
        tvAgeOrDuration3 = findViewById(R.id.tvAgeOrDuration3)

        try {
            // Request notification permission for Android 13+
            requestNotificationPermission()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            // Set up reminders
            ReminderReceiver.scheduleAllReminders(this)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            // Start heartbeat pulse animation on the love icons
            startPulseAnimation(ivIcon1)
            startPulseAnimation(ivIcon2)
            startPulseAnimation(ivIcon3)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startPulseAnimation(imageView: ImageView) {
        val kf0 = Keyframe.ofFloat(0f, 1f)
        val kf1 = Keyframe.ofFloat(0.15f, 1.2f)
        val kf2 = Keyframe.ofFloat(0.3f, 1.05f)
        val kf3 = Keyframe.ofFloat(0.45f, 1.25f)
        val kf4 = Keyframe.ofFloat(0.7f, 1f)
        val kf5 = Keyframe.ofFloat(1f, 1f)

        val pvhX = PropertyValuesHolder.ofKeyframe("scaleX", kf0, kf1, kf2, kf3, kf4, kf5)
        val pvhY = PropertyValuesHolder.ofKeyframe("scaleY", kf0, kf1, kf2, kf3, kf4, kf5)

        ObjectAnimator.ofPropertyValuesHolder(imageView, pvhX, pvhY).apply {
            duration = 1500
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.RESTART
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateRunnable)
        // Ensure widget is up to date
        EventWidgetProvider.updateAllWidgets(this)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }
    }

    fun updateUI() {
        val today = LocalDate.now()
        val sortedList = AnniversaryCalculator.getSortedEvents(today)

        // Bind Card 1 (Top / Next event)
        bindCard(
            sortedList[0],
            today,
            card1,
            tvTitle1,
            tvCountdownMD1,
            tvCountdownDays1,
            tvAgeOrDuration1
        )

        // Bind Card 2
        bindCard(
            sortedList[1],
            today,
            card2,
            tvTitle2,
            tvCountdownMD2,
            tvCountdownDays2,
            tvAgeOrDuration2
        )

        // Bind Card 3
        bindCard(
            sortedList[2],
            today,
            card3,
            tvTitle3,
            tvCountdownMD3,
            tvCountdownDays3,
            tvAgeOrDuration3
        )
    }

    private fun bindCard(
        sortedEvent: AnniversaryCalculator.SortedEvent,
        today: LocalDate,
        card: MaterialCardView,
        tvTitle: TextView,
        tvCountdownMD: TextView,
        tvCountdownDays: TextView,
        tvAgeOrDuration: TextView
    ) {
        val event = sortedEvent.info
        tvTitle.text = event.name

        // 1. Countdown format
        val diffMD = AnniversaryCalculator.calculateMDDiff(today, sortedEvent.nextOccurrence)
        val daysOnly = sortedEvent.daysRemaining

        if (daysOnly == 0L) {
            val celebrateText = if (event.isBirthday) "আজ শুভ জন্মদিন!" else "আজ শুভ বিবাহবার্ষিকী!"
            tvCountdownMD.text = AnniversaryCalculator.toBanglaDigits("আজই সেই শুভ দিন! ($celebrateText)")
            tvCountdownDays.text = AnniversaryCalculator.toBanglaDigits("০ দিন বাকি")
        } else {
            val mdString = if (diffMD.months > 0) {
                "${diffMD.months} মাস ${diffMD.days} দিন বাকি"
            } else {
                "${diffMD.days} দিন বাকি"
            }
            tvCountdownMD.text = AnniversaryCalculator.toBanglaDigits(mdString)
            tvCountdownDays.text = AnniversaryCalculator.toBanglaDigits("শুধুমাত্র $daysOnly দিন বাকি")
        }

        // 2. Age/Duration/Marriage timeline format
        val ageOrYear = sortedEvent.nextOccurrence.year - event.originalDate.year

        if (event.isBirthday) {
            val ageString = "আগামী জন্মদিনে বয়স হবে: $ageOrYear বছর"
            tvAgeOrDuration.text = AnniversaryCalculator.toBanglaDigits(ageString)
        } else {
            // Marriage event
            if (today.isBefore(event.originalDate)) {
                // Not married yet
                tvAgeOrDuration.text = AnniversaryCalculator.toBanglaDigits("বিয়ে হতে বাকি সময় (শুভ পরিণয়: 9 জানুয়ারি 2026)")
            } else {
                val durationYMD = AnniversaryCalculator.calculateYMDDiff(event.originalDate, today)
                val durationString = "বিবাহিত জীবনের অতিক্রান্ত সময়: ${durationYMD.years} বছর ${durationYMD.months} মাস ${durationYMD.days} দিন"
                tvAgeOrDuration.text = AnniversaryCalculator.toBanglaDigits(durationString)
            }
        }
    }
}
