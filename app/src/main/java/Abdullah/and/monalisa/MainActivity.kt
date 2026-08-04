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
import android.content.Intent
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import com.google.android.material.card.MaterialCardView
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private lateinit var lockableScrollView: LockableScrollView
    private lateinit var btnExpand: ImageButton
    private lateinit var layoutPasswordEntrance: LinearLayout
    private lateinit var tvPasswordDisplay: TextView

    private val banglaToEnglishMap = mapOf(
        '০' to '0', '১' to '1', '২' to '2', '৩' to '3', '৪' to '4',
        '৫' to '5', '৬' to '6', '৭' to '7', '৮' to '8', '৯' to '9'
    )
    private val englishToBanglaMap = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )

    private var currentPasswordInput = ""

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

        // Initialize Password Keyboard & scroll controls
        lockableScrollView = findViewById(R.id.lockableScrollView)
        btnExpand = findViewById(R.id.btnExpand)
        layoutPasswordEntrance = findViewById(R.id.layoutPasswordEntrance)
        tvPasswordDisplay = findViewById(R.id.tvPasswordDisplay)

        btnExpand.setOnClickListener {
            // Smooth scroll down to layoutPasswordEntrance
            lockableScrollView.post {
                lockableScrollView.smoothScrollTo(0, layoutPasswordEntrance.bottom)
            }
        }

        setupNumericKeyboard()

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

    private fun setupNumericKeyboard() {
        val keys = listOf(
            R.id.btnKey0 to "0",
            R.id.btnKey1 to "1",
            R.id.btnKey2 to "2",
            R.id.btnKey3 to "3",
            R.id.btnKey4 to "4",
            R.id.btnKey5 to "5",
            R.id.btnKey6 to "6",
            R.id.btnKey7 to "7",
            R.id.btnKey8 to "8",
            R.id.btnKey9 to "9"
        )

        for ((id, value) in keys) {
            findViewById<Button>(id).setOnClickListener {
                if (currentPasswordInput.length < 20) {
                    currentPasswordInput += value
                    updatePasswordDisplay()
                }
            }
        }

        findViewById<Button>(R.id.btnKeyDelete).setOnClickListener {
            if (currentPasswordInput.isNotEmpty()) {
                currentPasswordInput = currentPasswordInput.dropLast(1)
                updatePasswordDisplay()
            }
        }

        findViewById<Button>(R.id.btnKeyEnter).setOnClickListener {
            verifyPasswordAndProceed()
        }
    }

    private fun updatePasswordDisplay() {
        // Star mask using Bangla digits styled bullets or stars if requested.
        // The user says "User will see a type area... Also the number and text are in bangla too".
        // Let's display the input as bullet/dots, or Bangla digits of password? Let's display bullets or bullet-like symbols, or actual entered Bangla digits?
        // Wait, standard passwords are dot-masked or we can show bullet points, but let's show '*' or '•' for masked password, or the Bangla numbers themselves?
        // "User will see a type area... Also the number and text are in bangla too" usually implies showing bullet/dot mask, but let's show masked bullets, or just bullets. Let's do dots like '• • •' but using Bangla text or dots. Wait, let's show standard dots, e.g. "⚫" or "•" for security, or the actual Bangla numbers if they wanted that. Let's show bullet points: "•" for each digit, or the actual Bangla number if they are typed? No, password masking is standard, but to be safe and very cool, we can show bullets (•) so that password remains hidden, or show the actual Bangla numbers. Let's do bullet mask but styled. Wait, what if we show a bullet mask like "• • •"? Yes, "•" is perfect. Let's show "•" for each character.
        val masked = currentPasswordInput.map { "•" }.joinToString(" ")
        tvPasswordDisplay.text = masked
    }

    private fun verifyPasswordAndProceed() {
        val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val savedPassword = prefs.getString("password", "") ?: ""

        if (savedPassword.isEmpty()) {
            // First install: no password is set, pressing Enter with empty input unlocks
            if (currentPasswordInput.isEmpty()) {
                proceedToUnlockedScreen()
            } else {
                Toast.makeText(this, "অন্যের ব্যক্তিগত জিনিসে বিনা অনুমতিতে হাত দেয়া উচিত", Toast.LENGTH_LONG).show()
                currentPasswordInput = ""
                updatePasswordDisplay()
            }
        } else {
            if (currentPasswordInput == savedPassword) {
                proceedToUnlockedScreen()
            } else {
                Toast.makeText(this, "অন্যের ব্যক্তিগত জিনিসে বিনা অনুমতিতে হাত দেয়া উচিত", Toast.LENGTH_LONG).show()
                currentPasswordInput = ""
                updatePasswordDisplay()
            }
        }
    }

    private fun proceedToUnlockedScreen() {
        currentPasswordInput = ""
        updatePasswordDisplay()
        val intent = Intent(this, UnlockedActivity::class.java)
        startActivity(intent)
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
                tvAgeOrDuration.text = AnniversaryCalculator.toBanglaDigits("বিয়ে হতে বাকি সময় (শুভ পরিণয়: ২৯ মে ২০২৬)")
            } else {
                val durationYMD = AnniversaryCalculator.calculateYMDDiff(event.originalDate, today)
                val durationString = "বিবাহিত জীবনের অতিক্রান্ত সময়: ${durationYMD.years} বছর ${durationYMD.months} মাস ${durationYMD.days} দিন"
                tvAgeOrDuration.text = AnniversaryCalculator.toBanglaDigits(durationString)
            }
        }
    }
}
