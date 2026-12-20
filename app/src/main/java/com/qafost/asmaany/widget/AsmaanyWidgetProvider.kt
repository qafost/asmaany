package com.qafost.asmaany.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.KeyEvent
import android.widget.RemoteViews
import com.qafost.asmaany.MainActivity
import com.qafost.asmaany.R

/**
 * ويدجت الشاشة الرئيسية: عنوان الأغنية والفنان وزرارات تحكم.
 * الأزرار بتبعت أحداث ميديا للنظام، وخدمة التشغيل هي اللي بتنفّذها.
 */
class AsmaanyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> manager.updateAppWidget(id, buildViews(context, "", "", false)) }
    }

    companion object {
        fun refresh(context: Context, title: String, subtitle: String, isPlaying: Boolean) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, AsmaanyWidgetProvider::class.java))
            if (ids == null || ids.isEmpty()) return
            val views = buildViews(context, title, subtitle, isPlaying)
            ids.forEach { id -> manager.updateAppWidget(id, views) }
        }

        private fun buildViews(context: Context, title: String, subtitle: String, isPlaying: Boolean): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_player)
            views.setTextViewText(R.id.widget_title, title.ifBlank { "أسمعني" })
            views.setTextViewText(R.id.widget_subtitle, subtitle.ifBlank { "دوس تشغيل" })
            views.setImageViewResource(
                R.id.widget_toggle,
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
            )

            val open = PendingIntent.getActivity(
                context,
                1,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            views.setOnClickPendingIntent(R.id.widget_prev, mediaButton(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS, 2))
            views.setOnClickPendingIntent(R.id.widget_toggle, mediaButton(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, 3))
            views.setOnClickPendingIntent(R.id.widget_next, mediaButton(context, KeyEvent.KEYCODE_MEDIA_NEXT, 4))
            return views
        }

        private fun mediaButton(context: Context, keyCode: Int, requestCode: Int): PendingIntent {
            val intent = Intent(Intent.ACTION_MEDIA_BUTTON).apply {
                setPackage(context.packageName)
                putExtra(Intent.EXTRA_KEY_EVENT, KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
    }
}
