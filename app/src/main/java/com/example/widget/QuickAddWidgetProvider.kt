package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.util.MealTypes

class QuickAddWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.example.UPDATE_WIDGETS") {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = intent.getIntArrayExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS)
                ?: appWidgetManager.getAppWidgetIds(ComponentName(context, javaClass))
            appWidgetIds.forEach { updateQuickAddWidget(context, appWidgetManager, it) }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateQuickAddWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateQuickAddWidget(context, appWidgetManager, appWidgetId)
    }
}

internal fun updateQuickAddWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {
    val views = RemoteViews(context.packageName, R.layout.widget_quick_add)
    val isNothing = WidgetVisualRenderer.isNothingSkin(context)

    views.setInt(
        R.id.widget_quick_add_container,
        "setBackgroundResource",
        if (isNothing) R.drawable.widget_nothing_bg else R.drawable.widget_surface_bg
    )
    views.setInt(
        R.id.quick_add_btn_frame,
        "setBackgroundResource",
        if (isNothing) R.drawable.widget_nothing_pill_white_bg else R.drawable.widget_quick_add_btn_bg
    )
    views.setInt(R.id.quick_add_icon, "setColorFilter", 0xFF000000.toInt())
    views.setViewVisibility(R.id.quick_add_beacon, if (isNothing) View.VISIBLE else View.GONE)
    views.setTextViewText(
        R.id.quick_add_label,
        WidgetVisualRenderer.styledText(if (isNothing) "AGGIUNGI" else "Aggiungi", isNothing)
    )
    views.setTextColor(
        R.id.quick_add_label,
        if (isNothing) 0xFFE8E8E8.toInt() else 0xFFFFFFFF.toInt()
    )

    val searchIntent = Intent(context, MainActivity::class.java).apply {
        action = "WIDGET_ADD_FOOD"
        putExtra("MEAL_TYPE", MealTypes.SNACK)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    val searchPendingIntent = PendingIntent.getActivity(
        context,
        appWidgetId,
        searchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_quick_add_container, searchPendingIntent)

    WidgetVisualRenderer.applyWidgetViews(appWidgetManager, appWidgetId, views)
}
