package com.nothing.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.widget.RemoteViews
import androidx.core.content.res.ResourcesCompat
import java.text.SimpleDateFormat
import java.util.*

class NothingWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
        scheduleNextUpdate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == Intent.ACTION_TIME_TICK || 
            action == "com.nothing.widget.UPDATE_WIDGET" || 
            action == Intent.ACTION_TIME_CHANGED || 
            action == Intent.ACTION_TIMEZONE_CHANGED) {
            
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(ComponentName(context, NothingWidgetProvider::class.java))
            for (id in ids) {
                updateWidget(context, appWidgetManager, id)
            }
            if (action != Intent.ACTION_TIME_TICK) {
                scheduleNextUpdate(context)
            }
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextUpdate(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NothingWidgetProvider::class.java).apply {
            action = "com.nothing.widget.UPDATE_WIDGET"
        }
        val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        alarmManager.cancel(pendingIntent)
    }

    private fun scheduleNextUpdate(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NothingWidgetProvider::class.java).apply {
            action = "com.nothing.widget.UPDATE_WIDGET"
        }
        val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MINUTE, 1)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
    }

    private fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.nothing_widget_2x1)

        val calendar = Calendar.getInstance()
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        val totalDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val hour = String.format(Locale.US, "%02d", calendar.get(Calendar.HOUR_OF_DAY))
        val minute = String.format(Locale.US, "%02d", calendar.get(Calendar.MINUTE))

        val typeface = try {
            ResourcesCompat.getFont(context, R.font.ndot)
        } catch (e: Exception) {
            Typeface.MONOSPACE
        }

        val dateTypeface = try {
            ResourcesCompat.getFont(context, R.font.playfairdisplayvariablefont_wght)
        } catch (e: Exception) {
            typeface
        }

        val dateStr = SimpleDateFormat("MMM dd", Locale.US).format(calendar.time).uppercase(Locale.US)
        
        // Time: Massive 125f
        views.setImageViewBitmap(R.id.text_time_2x1, drawDotMatrixText("$hour:$minute", 800, 300, typeface, Color.WHITE, 125f))
        
        // Date: Serif font (Playfair)
        views.setImageViewBitmap(R.id.text_date_2x1, drawDotMatrixText(dateStr, 300, 50, dateTypeface, Color.WHITE, 18f))
        
        // Calendar tracker
        val dotMatrixBitmap = drawDotMatrixCalendar(totalDaysInMonth, dayOfMonth)
        views.setImageViewBitmap(R.id.image_dot_matrix, dotMatrixBitmap)

        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun drawDotMatrixText(text: String, width: Int, height: Int, typeface: Typeface?, color: Int, textSize: Float): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            this.color = color
            this.typeface = typeface
            this.textSize = textSize * 2f
            this.isAntiAlias = true
            this.textAlign = Paint.Align.LEFT
        }
        
        val bounds = Rect()
        paint.getTextBounds(text, 0, text.length, bounds)
        val y = height.toFloat() - (bounds.height() / 4f)
        
        canvas.drawText(text, 0f, y, paint)
        return bitmap
    }

    private fun drawDotMatrixCalendar(totalDays: Int, currentDay: Int): Bitmap {
        val size = 400
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val inactivePaint = Paint().apply {
            color = Color.parseColor("#262626")
            isAntiAlias = true
            style = Paint.Style.FILL
        }

        val activePaint = Paint().apply {
            color = Color.parseColor("#FF0800")
            isAntiAlias = true
            style = Paint.Style.FILL
        }

        val columns = 6
        val dotRadius = 20f
        val maxRows = (totalDays + columns - 1) / columns
        
        val drawArea = size * 0.85f
        val offset = (size - drawArea) / 2f
        
        val spacingX = drawArea / (columns - 1)
        val spacingY = drawArea / (maxRows - 1)

        for (i in 0 until totalDays) {
            val column = i % columns
            val row = i / columns
            val cx = offset + (column * spacingX)
            val cy = offset + (row * spacingY)
            if ((i + 1) <= currentDay) {
                canvas.drawCircle(cx, cy, dotRadius, activePaint)
            } else {
                canvas.drawCircle(cx, cy, dotRadius, inactivePaint)
            }
        }
        return bitmap
    }
}
