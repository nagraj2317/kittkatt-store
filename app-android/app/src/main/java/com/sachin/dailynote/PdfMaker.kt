package com.sachin.dailynote

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfMaker {

    fun demo(template: Int): Entry = Entry(
        0, "2026-12-08", "gu",
        "આજે એપનું પહેલું સ્ક્રીન બન્યું. બટન દબાવતાં પોપઅપ ખૂલે છે.",
        "એક નાનું પોપઅપ જે 3 સેમીના કાર્ડ જેવું દેખાય.",
        "ભાઈએ કહ્યું કે ટેમ્પલેટ પહેલા આખું જોવું જોઈએ.",
        "કાલે પ્રિન્ટ કરીને ચેક કરવું છે.",
        template
    )

    private const val W = 420
    private const val H = 595
    private const val M = 30f

    fun make(ctx: Context, e: Entry): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, 1).create())
        val c: Canvas = page.canvas
        when (e.template) {
            1 -> notebook(c, e)
            2 -> ledger(c, e)
            else -> morningPost(c, e)
        }
        doc.finishPage(page)
        val dir = File(ctx.getExternalFilesDir(null), "notes")
        if (!dir.exists()) dir.mkdirs()
        val f = File(dir, "DailyNote_${e.date}.pdf")
        f.outputStream().use { doc.writeTo(it) }
        doc.close()
        return f
    }

    private fun p(size: Float, color: Int, bold: Boolean = false, mono: Boolean = false): Paint =
        Paint().apply {
            isAntiAlias = true
            this.color = color
            textSize = size
            typeface = when {
                mono -> Typeface.MONOSPACE
                bold -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
                else -> Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            }
        }

    private fun wrap(text: String, paint: Paint, maxW: Float): List<String> {
        if (text.isBlank()) return emptyList()
        val out = ArrayList<String>()
        for (para in text.split("\n")) {
            var line = ""
            for (w in para.split(" ")) {
                val t = if (line.isEmpty()) w else "$line $w"
                if (paint.measureText(t) <= maxW || line.isEmpty()) line = t
                else { out.add(line); line = w }
            }
            if (line.isNotEmpty()) out.add(line)
        }
        return out
    }

    private fun pretty(date: String): String = try {
        val inF = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outF = SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH)
        outF.format(inF.parse(date) ?: Date())
    } catch (ex: Exception) { date }

    private fun sections(e: Entry): List<Pair<String, String>> {
        val list = ArrayList<Pair<String, String>>()
        if (e.main.isNotBlank()) list.add("MAIN" to e.main)
        if (e.idea.isNotBlank()) list.add("IDEA" to e.idea)
        if (e.joke.isNotBlank()) list.add("FUNNY" to e.joke)
        if (e.extra.isNotBlank()) list.add("ALSO" to e.extra)
        return list
    }

    private fun morningPost(c: Canvas, e: Entry) {
        c.drawColor(Color.WHITE)
        c.drawRect(0f, 0f, W.toFloat(), 92f, Paint().apply { color = Color.parseColor("#18140F") })
        val title = p(30f, Color.WHITE, bold = true)
        c.drawText("DAILY NOTE", M, 46f, title)
        c.drawText(pretty(e.date), M, 76f, p(14f, Color.parseColor("#E0A32E")))

        var y = 130f
        val head = p(11f, Color.parseColor("#B45309"), bold = true)
        val body = p(13f, Color.parseColor("#1F2937"))
        for ((k, v) in sections(e)) {
            c.drawText(k, M, y, head); y += 18f
            for (line in wrap(v, body, W - 2 * M)) { c.drawText(line, M, y, body); y += 18f }
            y += 12f
            if (y > H - 60) break
        }
        c.drawText("made with Daily Note", M, H - 24f, p(9f, Color.parseColor("#9CA3AF")))
    }

    private fun notebook(c: Canvas, e: Entry) {
        c.drawColor(Color.parseColor("#FFFDF7"))
        val linePaint = Paint().apply { color = Color.parseColor("#E5E7EB"); strokeWidth = 0.7f }
        var yy = 60f
        while (yy < H) { c.drawLine(M, yy, W - M, yy, linePaint); yy += 22f }
        c.drawLine(70f, 40f, 70f, H - 30f, Paint().apply { color = Color.parseColor("#F3C1C1"); strokeWidth = 1f })

        c.drawText(pretty(e.date), 84f, 70f, p(18f, Color.parseColor("#1F2937"), bold = true))
        var y = 100f
        val body = p(13f, Color.parseColor("#1F2937"))
        for ((_, v) in sections(e)) {
            for (line in wrap(v, body, W - 84f - M)) { c.drawText(line, 84f, y, body); y += 22f }
            y += 10f
            if (y > H - 40) break
        }
    }

    private fun ledger(c: Canvas, e: Entry) {
        c.drawColor(Color.WHITE)
        c.drawText("DAILY LEDGER", M, 44f, p(20f, Color.parseColor("#0F172A"), bold = true))
        c.drawText(pretty(e.date), M, 64f, p(11f, Color.parseColor("#6B7280")))
        var y = 92f
        val head = p(9f, Color.parseColor("#B45309"), bold = true)
        val body = p(12f, Color.parseColor("#111827"))
        val rule = Paint().apply { color = Color.parseColor("#E5E7EB"); strokeWidth = 0.8f }
        for ((k, v) in sections(e)) {
            c.drawText(k, M, y, head); y += 16f
            for (line in wrap(v, body, W - 2 * M)) { c.drawText(line, M, y, body); y += 16f }
            y += 6f
            c.drawLine(M, y, W - M, y, rule); y += 14f
            if (y > H - 40) break
        }
    }
}
