package Abdullah.and.monalisa

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class UnlockedActivity : AppCompatActivity() {

    private lateinit var tvSelectedDateDisplay: TextView
    private lateinit var rgPeriod: RadioGroup
    private lateinit var rbPeriodYes: RadioButton
    private lateinit var rbPeriodNo: RadioButton
    private lateinit var rgSex: RadioGroup
    private lateinit var rbSexYes: RadioButton
    private lateinit var rbSexNo: RadioButton
    private lateinit var layoutSexDetails: LinearLayout
    private lateinit var etSexCount: EditText
    private lateinit var layoutSexTimesContainer: LinearLayout
    private lateinit var tvPillAdvice: TextView
    private lateinit var rgPills: RadioGroup
    private lateinit var rbPillNone: RadioButton
    private lateinit var rbPillOne: RadioButton
    private lateinit var rbPillTwo: RadioButton
    private lateinit var btnSaveData: Button
    private lateinit var btnSettings: ImageButton
    private lateinit var btnEye: ImageButton

    private var sexTimeHelper: SexTimeHelper? = null
    private var isSecureMode = true // FLAG_SECURE on by default

    private lateinit var tvMonthYear: TextView
    private lateinit var btnPrevMonth: ImageButton
    private lateinit var btnNextMonth: ImageButton
    private lateinit var calendarGrid: GridLayout

    private var currentYearMonth: LocalDate = LocalDate.now().withDayOfMonth(1)
    private var selectedDate: LocalDate = LocalDate.now()

    private val banglaMonths = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable secure mode by default (screenshots restricted)
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )
        setContentView(R.layout.activity_unlocked)

        tvMonthYear = findViewById(R.id.tvMonthYear)
        btnPrevMonth = findViewById(R.id.btnPrevMonth)
        btnNextMonth = findViewById(R.id.btnNextMonth)
        calendarGrid = findViewById(R.id.calendarGrid)

        // Form Views
        tvSelectedDateDisplay = findViewById(R.id.tvSelectedDateDisplay)
        rgPeriod = findViewById(R.id.rgPeriod)
        rbPeriodYes = findViewById(R.id.rbPeriodYes)
        rbPeriodNo = findViewById(R.id.rbPeriodNo)
        rgSex = findViewById(R.id.rgSex)
        rbSexYes = findViewById(R.id.rbSexYes)
        rbSexNo = findViewById(R.id.rbSexNo)
        layoutSexDetails = findViewById(R.id.layoutSexDetails)
        etSexCount = findViewById(R.id.etSexCount)
        layoutSexTimesContainer = findViewById(R.id.layoutSexTimesContainer)
        tvPillAdvice = findViewById(R.id.tvPillAdvice)
        rgPills = findViewById(R.id.rgPills)
        rbPillNone = findViewById(R.id.rbPillNone)
        rbPillOne = findViewById(R.id.rbPillOne)
        rbPillTwo = findViewById(R.id.rbPillTwo)
        btnSaveData = findViewById(R.id.btnSaveData)
        btnSettings = findViewById(R.id.btnSettings)
        btnEye = findViewById(R.id.btnEye)

        // Init eye button icon: initially invisible (meaning secure mode ON, screenshots restricted)
        updateEyeButtonIcon()

        btnEye.setOnClickListener {
            toggleSecureMode()
        }

        btnSettings.setOnClickListener {
            showPasswordSettingsDialog()
        }

        rgSex.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbSexYes) {
                layoutSexDetails.visibility = View.VISIBLE
            } else {
                layoutSexDetails.visibility = View.GONE
            }
        }

        btnSaveData.setOnClickListener {
            saveCurrentFormData()
        }

        btnPrevMonth.setOnClickListener {
            currentYearMonth = currentYearMonth.minusMonths(1)
            renderCalendar()
        }

        btnNextMonth.setOnClickListener {
            currentYearMonth = currentYearMonth.plusMonths(1)
            renderCalendar()
        }

        // Swipe gesture configuration on the main top layout containing calendar
        val topHalf = findViewById<View>(R.id.layoutTopHalf)
        topHalf.setOnTouchListener(OnSwipeTouchListener(this,
            onSwipeLeft = {
                currentYearMonth = currentYearMonth.plusMonths(1)
                renderCalendar()
            },
            onSwipeRight = {
                currentYearMonth = currentYearMonth.minusMonths(1)
                renderCalendar()
            }
        ))

        renderCalendar()
        onDateSelected(selectedDate)
    }

    private fun renderCalendar() {
        calendarGrid.removeAllViews()

        // Month and Year Bangla formatting
        val monthBangla = banglaMonths[currentYearMonth.monthValue - 1]
        val yearBangla = AnniversaryCalculator.toBanglaDigits(currentYearMonth.year.toString())
        tvMonthYear.text = "$monthBangla $yearBangla"

        val firstOfMonth = currentYearMonth.withDayOfMonth(1)
        val lengthOfMonth = currentYearMonth.lengthOfMonth()

        // Week starts on Saturday (শনি).
        // Java DayOfWeek: Monday(1), Tuesday(2), Wednesday(3), Thursday(4), Friday(5), Saturday(6), Sunday(7)
        // Map DayOfWeek value to our index starting Saturday (0)
        // Saturday(6) -> 0
        // Sunday(7) -> 1
        // Monday(1) -> 2
        // Tuesday(2) -> 3
        // Wednesday(3) -> 4
        // Thursday(4) -> 5
        // Friday(5) -> 6
        val dayOfWeekVal = firstOfMonth.dayOfWeek.value
        val startOffset = when (dayOfWeekVal) {
            6 -> 0
            7 -> 1
            1 -> 2
            2 -> 3
            3 -> 4
            4 -> 5
            5 -> 6
            else -> 0
        }

        // Calculate dimensions dynamically to fit grid layout
        val gridWidth = calendarGrid.width
        val gridHeight = calendarGrid.height

        // Add blank padding cells for start offset
        for (i in 0 until startOffset) {
            val emptyView = View(this)
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }
            calendarGrid.addView(emptyView, params)
        }

        // Populate days
        val today = LocalDate.now()
        for (day in 1..lengthOfMonth) {
            val cellDate = currentYearMonth.withDayOfMonth(day)
            val dayOfWeek = cellDate.dayOfWeek.value // 1 (Mon) to 7 (Sun)
            val isFriday = (dayOfWeek == 5)

            val dayView = CalendarDayView(this).apply {
                setDayText(AnniversaryCalculator.toBanglaDigits(day.toString()))
                this.isFriday = isFriday
                this.isToday = (cellDate == today)
                this.isSelectedDay = (cellDate == selectedDate)

                if (isFriday) {
                    textView.setTextColor(android.graphics.Color.RED)
                } else {
                    textView.setTextColor(android.graphics.Color.BLACK)
                }

                // If today is rendering, start pulse effect
                if (cellDate == today) {
                    startPulseAnimation()
                }

                // Attach custom loaded decoration data from saved form values
                loadDayViewDecorations(this, cellDate)

                setOnClickListener {
                    // Update selection
                    selectedDate = cellDate
                    renderCalendar()
                    onDateSelected(cellDate)
                }
            }

            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }
            calendarGrid.addView(dayView, params)
        }

        // Post custom grid measure adjustment in case layout is drawing
        calendarGrid.post {
            adjustGridCellSizes()
        }
    }

    private fun adjustGridCellSizes() {
        val totalWidth = calendarGrid.width
        val totalHeight = calendarGrid.height
        val colCount = calendarGrid.columnCount
        val rowCount = calendarGrid.rowCount

        if (totalWidth <= 0 || totalHeight <= 0) return

        val cellWidth = totalWidth / colCount
        val cellHeight = totalHeight / rowCount

        for (i in 0 until calendarGrid.childCount) {
            val child = calendarGrid.getChildAt(i)
            val params = child.layoutParams
            params.width = cellWidth
            params.height = cellHeight
            child.layoutParams = params
        }
    }

    private fun loadDayViewDecorations(dayView: CalendarDayView, date: LocalDate) {
        val record = StorageHelper.getRecord(this, date)
        dayView.hasPeriod = record.hasPeriod
        dayView.pillCount = record.pillCount
        dayView.sexCount = if (record.hasSex) record.sexCount else 0
    }

    private fun onDateSelected(date: LocalDate) {
        selectedDate = date

        // Set the header
        val monthBangla = banglaMonths[date.monthValue - 1]
        val dayBangla = AnniversaryCalculator.toBanglaDigits(date.dayOfMonth.toString())
        val yearBangla = AnniversaryCalculator.toBanglaDigits(date.year.toString())
        tvSelectedDateDisplay.text = "নির্বাচিত তারিখ: $dayBangla $monthBangla $yearBangla"

        val record = StorageHelper.getRecord(this, date)

        // 1. Period
        if (record.hasPeriod) {
            rbPeriodYes.isChecked = true
        } else {
            rbPeriodNo.isChecked = true
        }

        // 2. Sex
        if (record.hasSex) {
            rbSexYes.isChecked = true
            layoutSexDetails.visibility = View.VISIBLE
            etSexCount.setText(record.sexCount.toString())
        } else {
            rbSexNo.isChecked = true
            layoutSexDetails.visibility = View.GONE
            etSexCount.setText("১")
        }

        // 3. Pills advice & count
        val showAdvice = StorageHelper.shouldOfferTwoPills(this, date)
        if (showAdvice) {
            tvPillAdvice.visibility = View.VISIBLE
        } else {
            tvPillAdvice.visibility = View.GONE
        }

        when (record.pillCount) {
            1 -> rbPillOne.isChecked = true
            2 -> rbPillTwo.isChecked = true
            else -> rbPillNone.isChecked = true
        }

        // Setup sex time slot helper
        sexTimeHelper = SexTimeHelper(
            this,
            layoutSexTimesContainer,
            etSexCount,
            record.sexTimes
        )
    }

    private fun updateEyeButtonIcon() {
        if (isSecureMode) {
            // Invisible state (screenshots disabled): Show indicator indicating "Restricted" / Secure mode is active.
            // Let's use standard Android eye off or similar drawable
            btnEye.setImageResource(android.R.drawable.button_onoff_indicator_off)
        } else {
            // Visible state (screenshots enabled): Show indicator indicating "Visible" / Secure mode is disabled.
            btnEye.setImageResource(android.R.drawable.button_onoff_indicator_on)
        }
    }

    private fun toggleSecureMode() {
        isSecureMode = !isSecureMode
        if (isSecureMode) {
            window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
            Toast.makeText(this, "স্ক্রিনশট নেওয়ার অনুমতি বন্ধ করা হয়েছে।", Toast.LENGTH_SHORT).show()
        } else {
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
            Toast.makeText(this, "স্ক্রিনশট নেওয়ার অনুমতি দেওয়া হয়েছে।", Toast.LENGTH_SHORT).show()
        }
        updateEyeButtonIcon()
    }

    private fun showPasswordSettingsDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_password_settings, null)
        val etOldPassword = dialogView.findViewById<EditText>(R.id.etOldPassword)
        val etNewPassword1 = dialogView.findViewById<EditText>(R.id.etNewPassword1)
        val etNewPassword2 = dialogView.findViewById<EditText>(R.id.etNewPassword2)
        val btnCancel = dialogView.findViewById<Button>(R.id.btnCancelSettings)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveSettings)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val oldPasswordInput = etOldPassword.text.toString()
            val newPassword1 = etNewPassword1.text.toString()
            val newPassword2 = etNewPassword2.text.toString()

            val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val savedPassword = prefs.getString("password", "") ?: ""

            // Validation
            if (savedPassword.isNotEmpty() && oldPasswordInput != savedPassword) {
                Toast.makeText(this, "পুরাতন পাসওয়ার্ডটি ভুল হয়েছে।", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword1.isEmpty()) {
                Toast.makeText(this, "নতুন পাসওয়ার্ড খালি হতে পারে না।", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Check only numbers
            if (!newPassword1.all { it.isDigit() }) {
                Toast.makeText(this, "পাসওয়ার্ডে শুধুমাত্র সংখ্যা ব্যবহার করুন।", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword1 != newPassword2) {
                Toast.makeText(this, "নতুন পাসওয়ার্ড দুটি মেলেনি।", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Save new password
            prefs.edit().putString("password", newPassword1).apply()
            Toast.makeText(this, "পাসওয়ার্ড সফলভাবে পরিবর্তন করা হয়েছে।", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun saveCurrentFormData() {
        val hasPeriod = rbPeriodYes.isChecked
        val hasSex = rbSexYes.isChecked
        val rawCount = etSexCount.text.toString().toIntOrNull() ?: 0
        val sexCount = if (hasSex) rawCount else 0
        val sexTimes = if (hasSex && sexTimeHelper != null) sexTimeHelper!!.getTimes() else emptyList()

        val pillCount = when {
            rbPillOne.isChecked -> 1
            rbPillTwo.isChecked -> 2
            else -> 0
        }

        val record = DayRecord(
            hasPeriod = hasPeriod,
            hasSex = hasSex,
            sexCount = sexCount,
            sexTimes = sexTimes,
            pillCount = pillCount
        )

        StorageHelper.saveRecord(this, selectedDate, record)
        Toast.makeText(this, "তথ্যাদি সফলভাবে সংরক্ষিত হয়েছে।", Toast.LENGTH_SHORT).show()

        // Re-render calendar so any changes are updated instantly
        renderCalendar()
        onDateSelected(selectedDate)
    }
}
