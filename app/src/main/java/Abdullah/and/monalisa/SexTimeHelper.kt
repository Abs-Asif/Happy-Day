package Abdullah.and.monalisa

import android.app.TimePickerDialog
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import java.time.format.DateTimeFormatter
import java.util.Calendar

class SexTimeHelper(
    private val context: Context,
    private val container: LinearLayout,
    private val countEditText: EditText,
    private var initialTimes: List<String> = emptyList()
) {

    private val timeFormat = DateTimeFormatter.ofPattern("hh:mm a")

    init {
        countEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val num = s?.toString()?.toIntOrNull() ?: 0
                rebuildSlots(num)
            }
        })
        val initialNum = countEditText.text.toString().toIntOrNull() ?: 1
        rebuildSlots(initialNum, true)
    }

    fun getTimes(): List<String> {
        val list = mutableListOf<String>()
        for (i in 0 until container.childCount) {
            val child = container.getChildAt(i)
            val btnTime = child.findViewById<Button>(R.id.btnSelectTime)
            list.add(btnTime?.text?.toString() ?: "১২:০০ PM")
        }
        return list
    }

    private fun rebuildSlots(count: Int, useInitialValues: Boolean = false) {
        container.removeAllViews()
        val num = if (count < 0) 0 else count

        for (i in 1..num) {
            val view = LayoutInflater.from(context).inflate(R.layout.item_sex_time_slot, container, false)
            val tvLabel = view.findViewById<TextView>(R.id.tvTimeLabel)
            val btnTime = view.findViewById<Button>(R.id.btnSelectTime)

            // Convert ordinal number to Bangla e.g. ১ম বার, ২য় বার, ৩য় বার, ৪র্থ বার etc.
            val prefix = getBanglaOrdinal(i)
            tvLabel.text = "$prefix বার:"

            val initialTime = if (useInitialValues && i - 1 < initialTimes.size) initialTimes[i - 1] else "১২:০০ PM"
            btnTime.text = initialTime

            btnTime.setOnClickListener {
                val calendar = Calendar.getInstance()
                val hour = calendar.get(Calendar.HOUR_OF_DAY)
                val minute = calendar.get(Calendar.MINUTE)

                val picker = TimePickerDialog(context, { _, h, m ->
                    val ampm = if (h < 12) "AM" else "PM"
                    val hour12 = if (h == 0) 12 else if (h > 12) h - 12 else h
                    val banglaHour = AnniversaryCalculator.toBanglaDigits(String.format("%02d", hour12))
                    val banglaMin = AnniversaryCalculator.toBanglaDigits(String.format("%02d", m))
                    val banglaAmPm = if (ampm == "AM") "এ.এম." else "পি.এম."
                    btnTime.text = "$banglaHour:$banglaMin $banglaAmPm"
                }, hour, minute, false)
                picker.show()
            }

            container.addView(view)
        }
    }

    private fun getBanglaOrdinal(n: Int): String {
        return when (n) {
            1 -> "১ম"
            2 -> "২য়"
            3 -> "৩য়"
            4 -> "৪র্থ"
            5 -> "৫ম"
            6 -> "৬ষ্ঠ"
            7 -> "৭ম"
            8 -> "৮ম"
            9 -> "৯ম"
            10 -> "১০ম"
            else -> AnniversaryCalculator.toBanglaDigits(n.toString()) + "তম"
        }
    }
}
