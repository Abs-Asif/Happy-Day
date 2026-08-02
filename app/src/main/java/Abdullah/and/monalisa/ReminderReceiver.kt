package Abdullah.and.monalisa

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDate
import java.time.ZoneId

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val eventName = intent.getStringExtra(EXTRA_EVENT_NAME) ?: "ইভেন্ট"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: "আসন্ন শুভ দিন!"
        val notificationId = intent.getIntExtra(EXTRA_NOTIF_ID, 9999)

        showNotification(context, eventName, message, notificationId)
    }

    private fun showNotification(context: Context, eventName: String, message: String, notificationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "happy_day_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "শুভ দিন অনুস্মারক",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "আসন্ন শুভ দিন এবং জন্মদিনের অনুস্মারক"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Tap action back to main activity
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_flower) // New flower icon
            .setContentTitle(eventName)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    companion object {
        const val EXTRA_EVENT_NAME = "extra_event_name"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_NOTIF_ID = "extra_notif_id"

        fun scheduleAllReminders(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val today = LocalDate.now()

            // Schedule for current year and next year to ensure reminders are always set
            val yearsToSchedule = listOf(0, 1)

            AnniversaryCalculator.trackedEvents.forEachIndexed { eventIndex, event ->
                val baseId = (eventIndex + 1) * 1000

                yearsToSchedule.forEach { yearOffset ->
                    val nextOccurrence = AnniversaryCalculator.getNextOccurrence(event.originalDate, today).plusYears(yearOffset.toLong())

                    // Intervals: 1 month (1), 15 days (2), 1 week (3), 2 days (4)
                    val intervals = listOf(
                        Interval(1, nextOccurrence.minusMonths(1), "আর মাত্র ১ মাস পর ${eventNameWithSuffix(event)}!", baseId + 1 + (yearOffset * 10)),
                        Interval(2, nextOccurrence.minusDays(15), "আর মাত্র ১৫ দিন পর ${eventNameWithSuffix(event)}!", baseId + 2 + (yearOffset * 10)),
                        Interval(3, nextOccurrence.minusDays(7), "আর মাত্র ১ সপ্তাহ পর ${eventNameWithSuffix(event)}!", baseId + 3 + (yearOffset * 10)),
                        Interval(4, nextOccurrence.minusDays(2), "আর মাত্র ২ দিন পর ${eventNameWithSuffix(event)}!", baseId + 4 + (yearOffset * 10))
                    )

                    intervals.forEach { interval ->
                        // Schedule at 9:00 AM on the target date
                        val triggerDateTime = interval.targetDate.atTime(9, 0)
                        val triggerMillis = triggerDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

                        // Only schedule future reminders
                        if (triggerMillis > System.currentTimeMillis()) {
                            val intent = Intent(context, ReminderReceiver::class.java).apply {
                                putExtra(EXTRA_EVENT_NAME, event.name)
                                putExtra(EXTRA_MESSAGE, AnniversaryCalculator.toBanglaDigits(interval.message))
                                putExtra(EXTRA_NOTIF_ID, interval.pendingIntentId)
                            }

                            val pendingIntent = PendingIntent.getBroadcast(
                                context,
                                interval.pendingIntentId,
                                intent,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )

                            scheduleAlarmCompat(alarmManager, triggerMillis, pendingIntent)
                        }
                    }
                }
            }
        }

        private fun scheduleAlarmCompat(
            alarmManager: AlarmManager,
            triggerMillis: Long,
            pendingIntent: PendingIntent
        ) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerMillis,
                            pendingIntent
                        )
                    } else {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerMillis,
                            pendingIntent
                        )
                    }
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                }
            } catch (e: SecurityException) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerMillis,
                            pendingIntent
                        )
                    } else {
                        alarmManager.set(
                            AlarmManager.RTC_WAKEUP,
                            triggerMillis,
                            pendingIntent
                        )
                    }
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        private fun eventNameWithSuffix(event: AnniversaryCalculator.EventInfo): String {
            return if (event.isBirthday) {
                "${event.personName}-এর জন্মদিন"
            } else {
                "বিবাহবার্ষিকী"
            }
        }

        private data class Interval(
            val id: Int,
            val targetDate: LocalDate,
            val message: String,
            val pendingIntentId: Int
        )
    }
}
