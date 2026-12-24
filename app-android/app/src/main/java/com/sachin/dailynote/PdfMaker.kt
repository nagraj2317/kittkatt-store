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
        template,
        ""
    )

    fun make(ctx: Context, e: Entry): File = makeWith(ctx, e.copy(template = Prefs(ctx).template))

    fun makePreview(ctx: Context, e: Entry): File = makeWith(ctx, e)

    private fun makeWith(ctx: Context, e2: Entry): File {
        Panchang.load(ctx)
        Festivals.load(ctx)
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, 1).create())
        val inks = Prefs(ctx).ink.split(",").filter { it.isNotBlank() }
            .map { runCatching { Color.parseColor(it) }.getOrDefault(Color.BLACK) }
        draw(page.canvas, e2, if (inks.isEmpty()) listOf(Color.BLACK) else inks, ctx)
        doc.finishPage(page)
        val dir = File(ctx.getExternalFilesDir(null), "notes")
        if (!dir.exists()) dir.mkdirs()
        val f = File(dir, "DailyNote_${e2.date}_${e2.template}.pdf")
        f.outputStream().use { doc.writeTo(it) }
        doc.close()
        return f
    }

    fun buildMonth(ctx: Context, monthKey: String): File? {
        Panchang.load(ctx)
        Festivals.load(ctx)
        val db = NoteDb(ctx)
        val entries = db.search("").filter { it.date.startsWith(monthKey) }.sortedBy { it.date }
        if (entries.isEmpty()) return null
        val tpl = Prefs(ctx).template
        val inks = Prefs(ctx).ink.split(",").filter { it.isNotBlank() }
            .map { runCatching { Color.parseColor(it) }.getOrDefault(Color.BLACK) }
        val doc = PdfDocument()
        entries.forEachIndexed { i, e ->
            val page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, i + 1).create())
            draw(page.canvas, e.copy(template = tpl), if (inks.isEmpty()) listOf(Color.BLACK) else inks, ctx)
            doc.finishPage(page)
        }
        val f = File(ctx.cacheDir, "DailyNote_$monthKey.pdf")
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
        val d = inF.parse(date)
        if (d == null) "તારીખ વગર" else SimpleDateFormat("d MMMM yyyy", Locale.ENGLISH).format(d)
    } catch (ex: Exception) { "તારીખ વગર" }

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

        run {
            val pl = Panchang.line(e.date).split("\n").filter { it.isNotBlank() }
            var py = top - 8f - (pl.size - 1) * 10f
            val pp = paint(8.5f, accent, pr.font)
            for (one in pl) { c.drawText(one, M, py, pp); py += 10f }
        }
        var y = top + 6f
        val onLines = pr.decor == "lines"
        if (onLines) y = 110f + 22f * Math.ceil(((y - 110f) / 22f).toDouble()).toFloat()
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
                if (!isH && !isSub) { pp.color = inks[lineNo % inks.size]; lineNo++ }
                for (piece in wrap(txt, pp, avail)) {
                    if (y > H - 50) break
                    if (hand) {
                        val jx = ((lineNo * 37) % 5 - 2) * 0.6f
                        val jy = ((lineNo * 53) % 5 - 2) * 0.5f
                        if (isBullet) c.drawText("•", M + 2f + jx, y + jy, pp)
                        c.drawText(piece, indent + jx, y + jy, pp)
                        y += 20f
                    } else {
                        if (isBullet) c.drawText("•", M + 2f, y, pp)
                        c.drawText(piece, indent, y, pp)
                        if (onLines) y = 110f + 22f * (Math.floor(((y - 110f) / 22f).toDouble()) + 1).toFloat()
                        else y += if (isH) 20f else 16f
                    }
                }
                if (isH) y += 4f
            }
            y += 10f
            continue
        }
        if (e.photo.isNotBlank()) {
            try {
                val bmp = android.graphics.BitmapFactory.decodeFile(e.photo)
                if (bmp != null) {
                    val maxW = W - 2 * M
                    val maxH = 110f
                    val sc = minOf(maxW / bmp.width, maxH / bmp.height)
                    val dw = bmp.width * sc
                    val dh = bmp.height * sc
                    c.drawBitmap(bmp, null, RectF((W - dw) / 2f, H - 140f, (W + dw) / 2f, H - 140f + dh), null)
                }
            } catch (ex: Exception) { }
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


    private fun flower(c: Canvas, cx: Float, cy: Float, r: Float, petal: Int, centre: Int) {
        val p = Paint().apply { color = petal; isAntiAlias = true }
        for (i in 0 until 5) {
            val a = Math.toRadians((i * 72).toDouble())
            val px = cx + (r * 0.8f * Math.cos(a)).toFloat()
            val py = cy + (r * 0.8f * Math.sin(a)).toFloat()
            c.drawCircle(px, py, r * 0.62f, p)
        }
        c.drawCircle(cx, cy, r * 0.42f, Paint().apply { color = centre })
    }

    private fun stem(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, col: Int) {
        val p = Paint().apply { color = col; strokeWidth = 2f; style = Paint.Style.STROKE }
        c.drawLine(x1, y1, x2, y2, p)
    }

    private fun leaf(c: Canvas, cx: Float, cy: Float, r: Float, col: Int) {
        val p = Paint().apply { color = col; isAntiAlias = true }
        c.save()
        c.rotate(-25f, cx, cy)
        c.drawOval(RectF(cx - r, cy - r * 0.5f, cx + r, cy + r * 0.5f), p)
        c.restore()
    }

    private fun star(c: Canvas, cx: Float, cy: Float, r: Float, col: Int) {
        val p = Paint().apply { color = col }
        val path = android.graphics.Path()
        path.moveTo(cx, cy - r)
        path.lineTo(cx + r * 0.3f, cy - r * 0.3f)
        path.lineTo(cx + r, cy)
        path.lineTo(cx + r * 0.3f, cy + r * 0.3f)
        path.lineTo(cx, cy + r)
        path.lineTo(cx - r * 0.3f, cy + r * 0.3f)
        path.lineTo(cx - r, cy)
        path.lineTo(cx - r * 0.3f, cy - r * 0.3f)
        path.close()
        c.drawPath(path, p)
    }

    private fun daisy(c: Canvas, cx: Float, cy: Float, r: Float) {
        val p = Paint().apply { color = Color.WHITE }
        for (i in 0 until 8) {
            val a = Math.toRadians((i * 45).toDouble())
            c.drawCircle(cx + (r * Math.cos(a)).toFloat(), cy + (r * Math.sin(a)).toFloat(), r * 0.45f, p)
        }
        c.drawCircle(cx, cy, r * 0.4f, Paint().apply { color = Color.parseColor("#FDD835") })
    }

    private fun tulip(c: Canvas, cx: Float, cy: Float, dir: Float) {
        val p = Paint().apply { color = Color.parseColor("#E53935") }
        c.drawOval(RectF(cx - 7f, cy - 10f, cx + 7f, cy + 6f), p)
        c.drawCircle(cx - 6f * dir, cy - 8f, 5f, p)
        c.drawCircle(cx + 6f * dir, cy - 8f, 5f, p)
        stem(c, cx, cy + 6f, cx, cy + 34f, Color.parseColor("#66BB6A"))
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

            "floral" -> {
                val g = Paint().apply { color = Color.parseColor("#8BC34A"); style = Paint.Style.STROKE; strokeWidth = 1.6f }
                c.drawRect(24f, 24f, W - 24f, H - 24f, g)
                val dot = Paint().apply { color = Color.parseColor("#1B5E20") }
                for (i in 0..4) {
                    val x = 24f + (W - 48f) * i / 4f
                    c.drawCircle(x, 24f, 2.4f, dot); c.drawCircle(x, H - 24f, 2.4f, dot)
                }
                flower(c, 52f, H - 130f, 16f, Color.parseColor("#F48FB1"), Color.parseColor("#FDD835"))
                flower(c, 84f, H - 96f, 12f, Color.parseColor("#F8BBD0"), Color.parseColor("#FDD835"))
                stem(c, 52f, H - 130f, 52f, H - 40f, Color.parseColor("#7CB342"))
            }
            "leaves" -> {
                leaf(c, 40f, 60f, 26f, Color.parseColor("#8D6E63"))
                leaf(c, W - 40f, 70f, 22f, Color.parseColor("#A1887F"))
                leaf(c, 46f, H - 70f, 24f, Color.parseColor("#6D4C41"))
                leaf(c, W - 50f, H - 80f, 20f, Color.parseColor("#8D6E63"))
                val d = Paint().apply { color = Color.parseColor("#B0A08E"); strokeWidth = 1f; style = Paint.Style.STROKE }
                var yy = 150f
                while (yy < H - 90) { c.drawLine(M + 6, yy, W - M - 6, yy, d); yy += 24f }
            }
            "stars" -> {
                val cols = arrayOf("#2E7D32", "#FDD835", "#1E88E5", "#FB8C00")
                val sp = arrayOf(30f to 70f, W - 34f to 96f, 28f to 210f, W - 30f to 250f, 40f to H - 90f, W - 44f to H - 120f)
                sp.forEachIndexed { i, p2 -> star(c, p2.first, p2.second, 7f, Color.parseColor(cols[i % cols.size])) }
                var yy = 170f
                while (yy < H - 90) {
                    c.drawCircle(30f, yy, 3.6f, Paint().apply { color = Color.parseColor(cols[(yy.toInt() / 40) % cols.size]) })
                    yy += 34f
                }
            }
            "daisies" -> {
                val d = Paint().apply {
                    color = Color.argb(170, 255, 255, 255); strokeWidth = 1.4f
                    pathEffect = android.graphics.DashPathEffect(floatArrayOf(3f, 5f), 0f)
                }
                var yy = 150f
                while (yy < H - 110) { c.drawLine(M, yy, W - M, yy, d); yy += 26f }
                daisy(c, 150f, H - 70f, 12f); daisy(c, 210f, H - 60f, 14f); daisy(c, 270f, H - 70f, 11f)
            }
            "tulips" -> {
                val p2 = Paint().apply { color = Color.parseColor("#F48FB1"); style = Paint.Style.STROKE; strokeWidth = 3f }
                val path = android.graphics.Path()
                path.moveTo(26f, 40f)
                path.cubicTo(W * 0.35f, 18f, W * 0.65f, 62f, W - 26f, 40f)
                c.drawPath(path, p2)
                tulip(c, 40f, 62f, 1f); tulip(c, W - 40f, 62f, -1f)
                tulip(c, 40f, H - 70f, 1f); tulip(c, W - 40f, H - 70f, -1f)
            }
            "watercolor" -> {
                val soft = arrayOf("#F8BBD0", "#FFE082", "#CE93D8", "#B2DFDB")
                soft.forEachIndexed { i, hex ->
                    val col = Color.parseColor(hex)
                    val a = Paint().apply { color = Color.argb(70, Color.red(col), Color.green(col), Color.blue(col)) }
                    c.drawCircle(60f + i * 95f, H - 60f + (i % 2) * 14f, 34f, a)
                }
                val d = Paint().apply { color = Color.parseColor("#C9B99A"); strokeWidth = 0.9f }
                var yy = 130f
                while (yy < H - 110) { c.drawLine(M, yy, W - M, yy, d); yy += 22f }
            }
            "bluefloral" -> {
                val dot = Paint().apply { color = Color.parseColor("#1A237E") }
                var x = 40f
                while (x < W - 30f) { c.drawCircle(x, 34f, 2.2f, dot); c.drawCircle(x, H - 34f, 2.2f, dot); x += 16f }
                var yy = 60f
                while (yy < H - 60f) { c.drawCircle(34f, yy, 2.2f, dot); c.drawCircle(W - 34f, yy, 2.2f, dot); yy += 16f }
                flower(c, 60f, H - 110f, 18f, Color.parseColor("#3949AB"), Color.parseColor("#0D47A1"))
                flower(c, W - 60f, 120f, 14f, Color.parseColor("#5C6BC0"), Color.parseColor("#0D47A1"))
            }
            "lavender" -> {
                val wash = Paint().apply { color = Color.argb(60, 179, 157, 219) }
                c.drawCircle(40f, 40f, 90f, wash)
                c.drawCircle(W - 40f, H - 40f, 110f, wash)
                val fr = Paint().apply { color = Color.parseColor("#7E57C2"); style = Paint.Style.STROKE; strokeWidth = 1.4f }
                c.drawRect(26f, 26f, W - 26f, H - 26f, fr)
                flower(c, W - 60f, 90f, 13f, Color.parseColor("#B39DDB"), Color.parseColor("#FDD835"))
                flower(c, 60f, H - 90f, 15f, Color.parseColor("#CE93D8"), Color.parseColor("#FDD835"))
            }
            "rules" -> {
                val p = Paint().apply { color = Color.argb(45, 120, 120, 120); strokeWidth = 0.7f }
                var y = 120f
                while (y < H) { c.drawLine(M, y, W - M, y, p); y += 34f }
            }
        }
    }
}
