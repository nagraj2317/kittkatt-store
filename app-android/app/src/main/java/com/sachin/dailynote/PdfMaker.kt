package com.sachin.dailynote

import android.content.Context
import android.graphics.Canvas
import android.graphics.RectF
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfMaker {

    private const val W = 420
    private const val H = 595
    private const val M = 30f

    fun demo(template: Int): Entry = Entry(
        0, "2026-12-08", "gu",
        "આજે એપનું પહેલું સ્ક્રીન બન્યું. બટન દબાવતાં પોપઅપ ખૂલે છે.",
        "એક નાનું કાર્ડ જે 3 સેમી જેવું લાગે, આખી સ્ક્રીન નહીં.",
        "ભાઈએ કહ્યું કે ટેમ્પલેટ પહેલા આખું જોવું જોઈએ.",
        "કાલે પ્રિન્ટ કરીને ચેક કરવું છે.",
        template
    )

    fun make(ctx: Context, e: Entry): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, 1).create())
        val inks = Prefs(ctx).ink.split(",").filter { it.isNotBlank() }
            .map { runCatching { Color.parseColor(it) }.getOrDefault(Color.BLACK) }
        draw(page.canvas, e, if (inks.isEmpty()) listOf(Color.BLACK) else inks, ctx)
        doc.finishPage(page)
        val dir = File(ctx.getExternalFilesDir(null), "notes")
        if (!dir.exists()) dir.mkdirs()
        val f = File(dir, "DailyNote_${e.date}_${e.template}.pdf")
        f.outputStream().use { doc.writeTo(it) }
        doc.close()
        return f
    }

    private fun paint(size: Float, color: Int, font: String, bold: Boolean = false): Paint =
        Paint().apply {
            isAntiAlias = true
            this.color = color
            textSize = size
            typeface = when (font) {
                "hand" -> Typeface.create("casual", if (bold) Typeface.BOLD else Typeface.NORMAL)
                "mono" -> Typeface.create(Typeface.MONOSPACE, if (bold) Typeface.BOLD else Typeface.NORMAL)
                "sans" -> Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
                else -> Typeface.create(Typeface.SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
            }
        }

    private fun wrap(text: String, p: Paint, maxW: Float): List<String> {
        if (text.isBlank()) return emptyList()
        val out = ArrayList<String>()
        for (para in text.split("\n")) {
            var line = ""
            for (w in para.split(" ")) {
                val t = if (line.isEmpty()) w else "$line $w"
                if (p.measureText(t) <= maxW || line.isEmpty()) line = t else { out.add(line); line = w }
            }
            if (line.isNotEmpty()) out.add(line)
        }
        return out
    }

    private fun pretty(date: String): String = try {
        val inF = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH).format(inF.parse(date) ?: Date())
    } catch (ex: Exception) { date }

    private fun sections(e: Entry): List<Pair<String, String>> {
        val l = ArrayList<Pair<String, String>>()
        if (e.main.isNotBlank()) l.add("MAIN" to e.main)
        if (e.idea.isNotBlank()) l.add("IDEA" to e.idea)
        if (e.joke.isNotBlank()) l.add("FUNNY" to e.joke)
        if (e.extra.isNotBlank()) l.add("ALSO" to e.extra)
        return l
    }

    private fun draw(c: Canvas, e: Entry, inks: List<Int>, ctx: Context) {
        val idx = if (e.template in Presets.list.indices) e.template else 0
        val pr = Presets.list[idx]
        val bg = Color.parseColor(pr.bg)
        val ink = Color.parseColor(pr.ink)
        val accent = Color.parseColor(pr.accent)
        c.drawColor(bg)

        decor(c, pr.decor, accent, bg)

        var top = M + 24f
        when (pr.header) {
            "band" -> {
                c.drawRect(0f, 0f, W.toFloat(), 84f, Paint().apply { color = accent })
                c.drawText("DAILY NOTE", M, 40f, paint(24f, bg, pr.font, true))
                c.drawText(pretty(e.date), M, 64f, paint(12f, bg, pr.font))
            }
            "big" -> {
                c.drawText(pretty(e.date), M, 70f, paint(28f, ink, pr.font, true))
                c.drawRect(M, 82f, W - M, 84f, Paint().apply { color = accent })
                top = 116f
            }
            "topline" -> {
                c.drawRect(M, M, W - M, M + 4f, Paint().apply { color = accent })
                c.drawText(pretty(e.date), M, M + 34f, paint(18f, ink, pr.font, true))
                top = M + 56f
            }
            "ribbon" -> {
                c.drawRect(M, M, W - M, M + 46f, Paint().apply { color = accent })
                c.drawText(pretty(e.date), M + 12f, M + 30f, paint(16f, bg, pr.font, true))
                top = M + 72f
            }
            "stub" -> {
                c.drawRect(M, M, W - M, M + 40f, Paint().apply { color = accent })
                c.drawText("No. ${e.date.replace("-", "")}", M + 10f, M + 26f, paint(13f, bg, "mono", true))
                c.drawText(pretty(e.date), M, M + 64f, paint(16f, ink, pr.font, true))
                top = M + 84f
            }
            "side" -> {
                c.drawRect(0f, 0f, 12f, H.toFloat(), Paint().apply { color = accent })
                c.drawText(pretty(e.date), M + 8f, M + 18f, paint(18f, ink, pr.font, true))
                top = M + 48f
            }
            "frame" -> {
                val f = Paint().apply { color = accent; style = Paint.Style.STROKE; strokeWidth = 2.5f }
                c.drawRect(14f, 14f, W - 14f, H - 14f, f)
                c.drawText(pretty(e.date), M, M + 20f, paint(18f, ink, pr.font, true))
                top = M + 50f
            }
            else -> {
                c.drawText(pretty(e.date), M, M + 18f, paint(17f, ink, pr.font, true))
                c.drawRect(M, M + 28f, M + 46f, M + 31f, Paint().apply { color = accent })
                top = M + 52f
            }
        }

        c.drawText(Panchang.line(e.date), M, top - 8f, paint(8.5f, accent, pr.font))
        var y = top + 6f
        val hand = pr.font == "hand"
        val head = paint(10f, accent, pr.font, true)
        val body = paint(if (hand) 14f else 12.5f, ink, pr.font)
        var lineNo = 0
        val useGlyphs = hand && Glyphs.count(ctx) > 0
        for ((k, v) in sections(e)) {
            if (y > H - 60) break
            c.drawText(k, M, y, head); y += 16f
            if (useGlyphs) {
                for (line in wrapGlyphs(v, ctx, 20f, W - 2 * M)) {
                    if (y > H - 50) break
                    drawGlyphLine(c, ctx, line, M, y, 20f)
                    y += 24f
                    lineNo++
                }
                y += 10f
                continue
            }
            for (raw in v.split("\n")) {
                val line = raw.trimEnd()
                if (line.isBlank()) { y += 8f; continue }
                val isH = line.startsWith("# ")
                val isSub = line.startsWith("## ")
                val isBullet = line.startsWith("- ")
                val isQuote = line.startsWith("> ")
                val txt = line
                    .removePrefix("## ").removePrefix("# ")
                    .removePrefix("- ").removePrefix("> ")
                    .trim()
                val pp = when {
                    isH -> paint(15f, accent, pr.font, true)
                    isSub -> paint(11.5f, ink, pr.font, true)
                    isQuote -> paint(11f, ink, pr.font).apply { isFakeBoldText = false; textSkewX = -0.1f }
                    else -> body
                }
                val indent = if (isBullet || isQuote) M + 10f else M
                val avail = W - indent - M
                for (piece in wrap(txt, pp, avail)) {
                    if (y > H - 50) break
                    if (hand) {
                        pp.color = inks[lineNo % inks.size]
                        val jx = ((lineNo * 37) % 5 - 2) * 0.6f
                        val jy = ((lineNo * 53) % 5 - 2) * 0.5f
                        if (isBullet) c.drawText("•", M + 2f + jx, y + jy, pp)
                        c.drawText(piece, indent + jx, y + jy, pp)
                        lineNo++
                        y += 20f
                    } else {
                        if (isBullet) c.drawText("•", M + 2f, y, pp)
                        c.drawText(piece, indent, y, pp)
                        y += if (isH) 20f else 16f
                    }
                }
                if (isH) y += 4f
            }
            y += 10f
            continue
        }
        c.drawText("Daily Note", M, H - 20f, paint(8f, accent, pr.font))
    }

    private fun glyphWidth(ctx: Context, text: String, lineH: Float): Float {
        var w = 0f
        for (ch in text) {
            if (ch == ' ') { w += lineH * 0.35f; continue }
            val b = Glyphs.glyph(ctx, ch.toString())
            w += if (b == null) lineH * 0.5f else (b.width * (lineH / b.height)) * 0.9f
        }
        return w
    }

    private fun wrapGlyphs(text: String, ctx: Context, lineH: Float, maxW: Float): List<String> {
        val out = ArrayList<String>()
        var line = ""
        for (word in text.split(" ")) {
            val trial = if (line.isEmpty()) word else "$line $word"
            if (glyphWidth(ctx, trial, lineH) <= maxW || line.isEmpty()) line = trial
            else { out.add(line); line = word }
        }
        if (line.isNotEmpty()) out.add(line)
        return out
    }

    private fun drawGlyphLine(c: Canvas, ctx: Context, text: String, x: Float, baseline: Float, lineH: Float) {
        var cx = x
        for (ch in text) {
            if (ch == ' ') { cx += lineH * 0.35f; continue }
            val b = Glyphs.glyph(ctx, ch.toString())
            if (b == null) { cx += lineH * 0.5f; continue }
            val sc = lineH / b.height
            val w = b.width * sc
            val dst = RectF(cx, baseline - lineH, cx + w, baseline)
            c.drawBitmap(b, null, dst, null)
            cx += w * 0.9f
        }
    }

    private fun decor(c: Canvas, kind: String, accent: Int, bg: Int) {
        when (kind) {
            "lines" -> {
                val p = Paint().apply { color = Color.argb(60, Color.red(accent), Color.green(accent), Color.blue(accent)); strokeWidth = 0.7f }
                var y = 110f
                while (y < H) { c.drawLine(M, y, W - M, y, p); y += 22f }
            }
            "grid" -> {
                val p = Paint().apply { color = Color.argb(40, Color.red(accent), Color.green(accent), Color.blue(accent)); strokeWidth = 0.6f }
                var x = 0f
                while (x < W) { c.drawLine(x, 0f, x, H.toFloat(), p); x += 26f }
                var y = 0f
                while (y < H) { c.drawLine(0f, y, W.toFloat(), y, p); y += 26f }
            }
            "dots" -> {
                val p = Paint().apply { color = Color.argb(50, Color.red(accent), Color.green(accent), Color.blue(accent)) }
                var y = 20f
                while (y < H) {
                    var x = 20f
                    while (x < W) { c.drawCircle(x, y, 1.2f, p); x += 24f }
                    y += 24f
                }
            }
            "rules" -> {
                val p = Paint().apply { color = Color.argb(45, 120, 120, 120); strokeWidth = 0.7f }
                var y = 120f
                while (y < H) { c.drawLine(M, y, W - M, y, p); y += 34f }
            }
        }
    }
}
