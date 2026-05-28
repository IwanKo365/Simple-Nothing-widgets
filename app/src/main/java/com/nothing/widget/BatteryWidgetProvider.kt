package com.nothing.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.*
import android.os.BatteryManager
import android.widget.RemoteViews
import java.util.*

class BatteryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
        scheduleNextUpdate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.nothing.widget.UPDATE_BATTERY" || 
            intent.action == Intent.ACTION_BATTERY_CHANGED ||
            intent.action == Intent.ACTION_POWER_CONNECTED ||
            intent.action == Intent.ACTION_POWER_DISCONNECTED) {
            
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, BatteryWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, appWidgetManager, id)
            }
            scheduleNextUpdate(context)
        }
    }

    private fun scheduleNextUpdate(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, BatteryWidgetProvider::class.java).apply {
            action = "com.nothing.widget.UPDATE_BATTERY"
        }
        val pendingIntent = PendingIntent.getBroadcast(context, 1, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        
        val nextTime = System.currentTimeMillis() + 5 * 60 * 1000
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTime, pendingIntent)
    }

    private fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.battery_widget)
        
        val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { ifilter ->
            context.applicationContext.registerReceiver(null, ifilter)
        }
        
        val level: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale: Int = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level != -1 && scale != -1) (level * 100 / scale.toFloat()).toInt() else 0

        val batteryBitmap = drawBatteryDotMatrix(batteryPct)
        views.setImageViewBitmap(R.id.image_battery_dots, batteryBitmap)
        
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun drawBatteryDotMatrix(percent: Int): Bitmap {
        val width = 600
        val height = 300
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val inactivePaint = Paint().apply {
            color = Color.parseColor("#262626")
            isAntiAlias = true
            style = Paint.Style.FILL
        }

        val activePaint = Paint().apply {
            color = Color.WHITE // Dots are white
            isAntiAlias = true
            style = Paint.Style.FILL
        }

        // Define battery shape grid
        val cols = 18
        val rows = 8
        val dotRadius = 12f
        val spacing = 30f
        
        val startX = (width - (cols * spacing)) / 2f
        val startY = (height - (rows * spacing)) / 2f

        // Draw battery body dots
        val activeDotsCount = (percent / 100f * (cols * rows)).toInt()
        var dotIndex = 0
        
        for (c in 0 until cols) {
            for (r in 0 until rows) {
                val cx = startX + c * spacing
                val cy = startY + r * spacing
                
                if (dotIndex < activeDotsCount) {
                    canvas.drawCircle(cx, cy, dotRadius, activePaint)
                } else {
                    canvas.drawCircle(cx, cy, dotRadius, inactivePaint)
                }
                dotIndex++
            }
        }

        // Draw battery tip
        val tipCols = 2
        val tipRows = 4
        val tipStartX = startX + cols * spacing
        val tipStartY = startY + (rows - tipRows) / 2f * spacing
        
        for (c in 0 until tipCols) {
            for (r in 0 until tipRows) {
                val cx = tipStartX + c * spacing
                val cy = tipStartY + r * spacing
                canvas.drawCircle(cx, cy, dotRadius, inactivePaint)
            }
        }

        return bitmap
    }
}
