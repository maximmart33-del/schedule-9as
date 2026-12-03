package com.rishka.raspisanie9a

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews

class ScheduleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
        scheduleNextUpdate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == ACTION_REFRESH || action == Intent.ACTION_TIME_CHANGED || action == Intent.ACTION_TIMEZONE_CHANGED) {
            updateAllWidgets(context)
            scheduleNextUpdate(context)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextUpdate(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(getRefreshPendingIntent(context))
    }

    companion object {
        const val ACTION_REFRESH = "com.rishka.raspisanie9a.ACTION_REFRESH_WIDGET"

        private val ROW_IDS = intArrayOf(
            R.id.row_0, R.id.row_1, R.id.row_2, R.id.row_3,
            R.id.row_4, R.id.row_5, R.id.row_6, R.id.row_7
        )
        private val TIME_IDS = intArrayOf(
            R.id.time_0, R.id.time_1, R.id.time_2, R.id.time_3,
            R.id.time_4, R.id.time_5, R.id.time_6, R.id.time_7
        )
        private val SUBJ_IDS = intArrayOf(
            R.id.subj_0, R.id.subj_1, R.id.subj_2, R.id.subj_3,
            R.id.subj_4, R.id.subj_5, R.id.subj_6, R.id.subj_7
        )
        private val ROOM_IDS = intArrayOf(
            R.id.room_0, R.id.room_1, R.id.room_2, R.id.room_3,
            R.id.room_4, R.id.room_5, R.id.room_6, R.id.room_7
        )

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ScheduleWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        private fun getRefreshPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, ScheduleWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            return PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun scheduleNextUpdate(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val triggerAt = System.currentTimeMillis() + 60_000L
            alarmManager.set(AlarmManager.RTC, triggerAt, getRefreshPendingIntent(context))
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val cal = ScheduleData.moscowCalendar()
            val schoolDay = ScheduleData.getSchoolDayNumber(cal)
            val lessons = ScheduleData.getDayLessons(schoolDay)
            val status = ScheduleData.computeStatus(cal, lessons)

            // Шапка и футер
            views.setTextViewText(R.id.widget_date, ScheduleData.getHeaderDate(cal))
            views.setTextViewText(R.id.widget_footer, "Уроки: ${lessons.first().start}–${lessons.last().end}")

            // Список уроков (только время начала, предмет и кабинет)
            for (i in 0 until 8) {
                if (i < lessons.size) {
                    val l = lessons[i]
                    val isActive = i == status.activeLessonIndex
                    views.setViewVisibility(ROW_IDS[i], View.VISIBLE)
                    views.setTextViewText(TIME_IDS[i], l.start)
                    views.setTextViewText(SUBJ_IDS[i], l.subject)
                    views.setTextViewText(ROOM_IDS[i], l.room)

                    views.setInt(
                        ROW_IDS[i],
                        "setBackgroundResource",
                        if (isActive) R.drawable.lesson_active_bg else android.R.color.transparent
                    )
                    views.setTextColor(
                        TIME_IDS[i],
                        Color.parseColor(if (isActive) "#38BDF8" else "#93C5FD")
                    )
                    views.setTextColor(
                        SUBJ_IDS[i],
                        Color.parseColor(if (isActive) "#FFFFFF" else "#E0F2FE")
                    )
                } else {
                    views.setViewVisibility(ROW_IDS[i], View.GONE)
                }
            }

            // Правая колонка статуса
            views.setTextViewText(R.id.status_label, status.label)
            views.setTextViewText(R.id.status_headline, status.headline)
            views.setTextViewTextSize(
                R.id.status_headline,
                TypedValue.COMPLEX_UNIT_SP,
                if (status.headlineIsBig) 18f else 13.5f
            )
            views.setTextViewText(R.id.status_line1, status.line1)
            if (status.line2.isNotEmpty()) {
                views.setViewVisibility(R.id.status_line2, View.VISIBLE)
                views.setTextViewText(R.id.status_line2, status.line2)
            } else {
                views.setViewVisibility(R.id.status_line2, View.GONE)
            }

            // Клик по виджету открывает полноэкранное приложение
            val openAppIntent = Intent(context, MainActivity::class.java)
            val openAppPending = PendingIntent.getActivity(
                context,
                2001,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openAppPending)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
