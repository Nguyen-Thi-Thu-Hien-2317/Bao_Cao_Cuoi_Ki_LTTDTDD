package com.nhom16.studyflow

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import org.json.JSONObject
import java.time.LocalDate

class StudyWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { render(context, manager, it) }
    }
    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        render(context, manager, id)
    }
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == REFRESH) refresh(context)
    }
    companion object {
        private const val REFRESH = "com.nhom16.studyflow.WIDGET_REFRESH"
        const val ACTION = "widget_action"
        const val TASK = "widget_task"
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(ComponentName(context, StudyWidget::class.java)).forEach { render(context, manager, it) }
        }
        private fun open(context: Context, code: Int, action: String, task: Int = 0): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(ACTION, action)
                putExtra(TASK, task)
            }
            return PendingIntent.getActivity(context, code, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        private fun render(context: Context, manager: AppWidgetManager, id: Int) {
            val prefs = context.getSharedPreferences("nhom16_studyflow_v1", Context.MODE_PRIVATE)
            val visible = prefs.getBoolean("widget_visible", false)
            val tasks = runCatching { JSONObject(prefs.getString("data", "{}") ?: "{}").optJSONArray("tasks") }.getOrNull()
            val rows = if (!visible || tasks == null) emptyList() else (0 until tasks.length()).mapNotNull { tasks.optJSONObject(it) }
            val pending = rows.filter { it.optString("status") != "Hoàn thành" }.sortedBy { it.optString("deadline") }
            val done = rows.count { it.optString("status") == "Hoàn thành" }
            val percent = if (rows.isEmpty()) 0 else done * 100 / rows.size
            val views = RemoteViews(context.packageName, R.layout.study_widget)
            views.setTextViewText(R.id.widget_title, "StudyFlow")
            views.setTextViewText(R.id.widget_summary, if (visible) "$done/${rows.size} hoàn thành · $percent%" else "Mở StudyFlow để đăng nhập")
            views.setProgressBar(R.id.widget_progress, 100, percent, false)
            val height = manager.getAppWidgetOptions(id).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 240)
            val count = when { height < 195 -> 1; height < 240 -> 2; else -> 3 }
            val rowIds = intArrayOf(R.id.widget_row_1, R.id.widget_row_2, R.id.widget_row_3)
            val names = intArrayOf(R.id.widget_name_1, R.id.widget_name_2, R.id.widget_name_3)
            val dates = intArrayOf(R.id.widget_date_1, R.id.widget_date_2, R.id.widget_date_3)
            views.setViewVisibility(R.id.widget_empty, if (visible && pending.isEmpty()) View.VISIBLE else View.GONE)
            views.setTextViewText(R.id.widget_empty, "Không có công việc đang chờ")
            val today = LocalDate.now()
            for (i in rowIds.indices) {
                val task = pending.getOrNull(i)
                views.setViewVisibility(rowIds[i], if (task != null && i < count) View.VISIBLE else View.GONE)
                if (task == null || i >= count) continue
                val date = runCatching { LocalDate.parse(task.optString("deadline")) }.getOrNull()
                val priority = task.optString("priority")
                val label = when { date == null -> task.optString("deadline"); date.isBefore(today) -> "Quá hạn"; date == today -> "Hôm nay"; date == today.plusDays(1) -> "Ngày mai"; else -> formatDate(date.toString()) }
                views.setTextViewText(names[i], task.optString("title"))
                views.setTextViewText(dates[i], "$priority · $label")
                views.setTextColor(dates[i], Color.parseColor(when { date != null && date.isBefore(today) -> "#FCA5A5"; priority == "Cao" -> "#FCA5A5"; priority == "Vừa" -> "#FCD34D"; else -> "#86EFAC" }))
                views.setOnClickPendingIntent(rowIds[i], open(context, id * 10 + i + 1, "task", task.optInt("id")))
            }
            views.setOnClickPendingIntent(R.id.widget_root, open(context, id * 10, "home"))
            views.setOnClickPendingIntent(R.id.widget_add, open(context, id * 10 + 4, "add"))
            views.setOnClickPendingIntent(R.id.widget_voice, open(context, id * 10 + 5, "voice"))
            views.setOnClickPendingIntent(R.id.widget_calendar, open(context, id * 10 + 6, "calendar"))
            views.setOnClickPendingIntent(R.id.widget_refresh, PendingIntent.getBroadcast(context, id, Intent(context, StudyWidget::class.java).setAction(REFRESH), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            manager.updateAppWidget(id, views)
        }
    }
}
