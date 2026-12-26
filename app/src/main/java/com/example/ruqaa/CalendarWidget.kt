package com.example.ruqaa

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.icu.util.Calendar
import android.icu.util.GregorianCalendar
import android.icu.util.IslamicCalendar
import android.widget.RemoteViews

class CalendarWidget : AppWidgetProvider() {
    private val days = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
    private val short = listOf("ح", "ن", "ث", "ر", "خ", "ج", "س")
    private val gMonths = listOf("كانون الثاني", "شباط", "آذار", "نيسان", "أيار", "حزيران",
        "تموز", "آب", "أيلول", "تشرين الأول", "تشرين الثاني", "كانون الأول")
    private val hMonths = listOf("محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة")

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != AppWidgetManager.ACTION_APPWIDGET_UPDATE) refresh(context)
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refresh(context)

    private fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, CalendarWidget::class.java))
        if (ids.isEmpty()) return
        val views = RemoteViews(context.packageName, R.layout.widget)
        views.setImageViewBitmap(R.id.canvas, draw(context))
        manager.updateAppWidget(ids, views)
        scheduleMidnight(context)
    }

    private fun scheduleMidnight(context: Context) {
        val next = GregorianCalendar().apply {
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 5)
        }
        val pending = PendingIntent.getBroadcast(context, 0,
            Intent(context, CalendarWidget::class.java).setAction("com.example.ruqaa.REFRESH"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        context.getSystemService(AlarmManager::class.java).set(AlarmManager.RTC, next.timeInMillis, pending)
    }

    private fun draw(context: Context): Bitmap {
        val bitmap = Bitmap.createBitmap(1000, 700, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        ornament(canvas)

        val face = try { Typeface.createFromAsset(context.assets, "aref_ruqaa.ttf") }
                   catch (e: RuntimeException) { Typeface.SERIF }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = face; textAlign = Paint.Align.CENTER }

        val g = GregorianCalendar()
        val h = IslamicCalendar().apply { calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA }
        val gTitle = "${gMonths[g.get(Calendar.MONTH)]} ${g.get(Calendar.YEAR)}"
        val hTitle = "${hMonths[h.get(Calendar.MONTH)]} ${h.get(Calendar.YEAR)}"

        paint.color = Color.parseColor("#F5E6B8"); paint.textSize = 44f
        canvas.drawText("${days[g.get(Calendar.DAY_OF_WEEK) - 1]}  ${g.get(Calendar.DAY_OF_MONTH)} $gTitle", 500f, 65f, paint)
        canvas.drawText("${h.get(Calendar.DAY_OF_MONTH)} $hTitle هـ", 500f, 135f, paint)

        month(canvas, paint, g, gTitle, 515f)   // right side
        month(canvas, paint, h, hTitle, 15f)    // left side
        return bitmap
    }

    private fun month(canvas: Canvas, paint: Paint, today: Calendar, title: String, left: Float) {
        val width = 470f
        val cell = width / 7
        paint.color = Color.parseColor("#C9A75A"); paint.textSize = 42f
        canvas.drawText(title, left + width / 2, 220f, paint)
        paint.textSize = 30f
        for (i in 0..6) canvas.drawText(short[i], left + width - cell * (i + 0.5f), 285f, paint)

        val first = (today.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
        val offset = first.get(Calendar.DAY_OF_WEEK) - 1
        for (day in 1..today.getActualMaximum(Calendar.DAY_OF_MONTH)) {
            val pos = offset + day - 1
            val x = left + width - cell * (pos % 7 + 0.5f)
            val y = 355f + (pos / 7) * 62f
            paint.color = Color.WHITE
            if (day == today.get(Calendar.DAY_OF_MONTH)) {
                paint.color = Color.parseColor("#C9A75A")
                canvas.drawCircle(x, y - 11f, 30f, paint)
                paint.color = Color.parseColor("#0A1F44")
            }
            canvas.drawText(day.toString(), x, y, paint)
        }
    }

    /** Faint repeating eight-pointed stars (two rotated squares). */
    private fun ornament(canvas: Canvas) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2f; color = Color.argb(40, 201, 167, 90)
        }
        for (x in 0..1000 step 125) for (y in 0..700 step 125) {
            canvas.save()
            canvas.translate(x.toFloat(), y.toFloat())
            repeat(2) { canvas.drawRect(-44f, -44f, 44f, 44f, p); canvas.rotate(45f) }
            canvas.drawCircle(0f, 0f, 22f, p)
            canvas.restore()
        }
    }
}
