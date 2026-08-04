package Abdullah.and.monalisa

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class DayRecord(
    val hasPeriod: Boolean = false,
    val hasSex: Boolean = false,
    val sexCount: Int = 0,
    val sexTimes: List<String> = emptyList(),
    val pillCount: Int = 0 // 0, 1, 2
)

object StorageHelper {

    private const val PREFS_NAME = "calendar_data_prefs"

    fun saveRecord(context: Context, date: LocalDate, record: DayRecord) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = JSONObject().apply {
            put("hasPeriod", record.hasPeriod)
            put("hasSex", record.hasSex)
            put("sexCount", record.sexCount)
            put("sexTimes", JSONArray(record.sexTimes))
            put("pillCount", record.pillCount)
        }
        prefs.edit().putString(date.toString(), json.toString()).apply()
    }

    fun getRecord(context: Context, date: LocalDate): DayRecord {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val str = prefs.getString(date.toString(), null) ?: return DayRecord()
        return try {
            val json = JSONObject(str)
            val timesArray = json.optJSONArray("sexTimes")
            val timesList = mutableListOf<String>()
            if (timesArray != null) {
                for (i in 0 until timesArray.length()) {
                    timesList.add(timesArray.getString(i))
                }
            }
            DayRecord(
                hasPeriod = json.optBoolean("hasPeriod", false),
                hasSex = json.optBoolean("hasSex", false),
                sexCount = json.optInt("sexCount", 0),
                sexTimes = timesList,
                pillCount = json.optInt("pillCount", 0)
            )
        } catch (e: Exception) {
            e.printStackTrace()
            DayRecord()
        }
    }

    /**
     * If মাসিক চলছে is হ্যাঁ, and birth control pill's answer is না, then next day offer 2 pills.
     * "If মাসিক চলছে is হ্যাঁ, and this one's answer is না, then the next day offer 2 pills. If more then 2 days are recorded with না, then act normal."
     * Let's calculate missed pill sequence for a given date.
     */
    fun shouldOfferTwoPills(context: Context, targetDate: LocalDate): Boolean {
        // Look at previous days.
        // We need to count consecutive preceding days where period is YES and pill is NO/NONE.
        // Let's inspect targetDate - 1, targetDate - 2, etc.
        var missedCount = 0
        var checkDate = targetDate.minusDays(1)

        while (true) {
            val record = getRecord(context, checkDate)
            if (record.hasPeriod && record.pillCount == 0) {
                missedCount++
                checkDate = checkDate.minusDays(1)
            } else {
                break
            }
        }

        // "If more than 2 days are recorded with না, then act normal."
        // Meaning if missedCount is 1 or 2, then we should offer/suggest 2 pills.
        return missedCount in 1..2
    }
}
