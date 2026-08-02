package Abdullah.and.monalisa

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate

class EventWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == AppWidgetManager.ACTION_APPWIDGET_UPDATE) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, EventWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val today = LocalDate.now()
            val sortedList = AnniversaryCalculator.getSortedEvents(today)
            val nextEvent = sortedList[0] // The closest next event

            val views = RemoteViews(context.packageName, R.layout.widget_layout)

            // Set Title
            views.setTextViewText(R.id.widget_title, nextEvent.info.name)

            // Set Countdown text (Days-only)
            val daysOnly = nextEvent.daysRemaining
            val countdownText = if (daysOnly == 0L) {
                if (nextEvent.info.isBirthday) "আজ শুভ জন্মদিন!" else "আজ শুভ বিবাহবার্ষিকী!"
            } else {
                "শুধুমাত্র $daysOnly দিন বাকি"
            }
            views.setTextViewText(R.id.widget_countdown, AnniversaryCalculator.toBanglaDigits(countdownText))

            // Intent to open MainActivity on widget click
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_background, pendingIntent)

            // Instruct the widget manager to update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, EventWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}
