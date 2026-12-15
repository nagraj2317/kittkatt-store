package com.sachin.dailynote

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File

object FontSheet {

    const val PW = 595
    const val PH = 842
    const val MARGIN = 30f
    const val COLS = 8
    const val CELL = 66f

    fun cellRect(i: Int): FloatArray {
        val col = i % COLS
        val row = i / COLS
        val x = MARGIN + col * CELL
        val y = MARGIN + 60f + row * CELL
        return floatArrayOf(x, y, x + CELL, y + CELL)
    }

    fun rowsNeeded(n: Int): Int = (n + COLS - 1) / COLS

    fun make(ctx: Context, lang: String): File {
        val chars = Charsets.forLang(lang)
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(PW, PH, 1).create())
        val c: Canvas = page.canvas
        c.drawColor(Color.WHITE)

        val title = Paint().apply {
            isAntiAlias = true; color = Color.parseColor("#111111"); textSize = 18f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val sub = Paint().apply {
            isAntiAlias = true; color = Color.parseColor("#666666"); textSize = 10f
        }
        val label = Paint().apply {
            isAntiAlias = true; color = Color.parseColor("#999999"); textSize = 8f
        }
        val line = Paint().apply {
            color = Color.parseColor("#DDDDDD"); strokeWidth = 1f; style = Paint.Style.STROKE
        }

        c.drawText("Daily Note - handwriting sheet", MARGIN, MARGIN + 10f, title)
        c.drawText(
            Charsets.name(lang) + "  ·  write one character in each box, with a black pen, on a plain white sheet",
            MARGIN, MARGIN + 26f, sub
        )
        c.drawText("photograph the whole page flat, then upload it in the app", MARGIN, MARGIN + 40f, sub)

        chars.forEachIndexed { i, ch ->
            val r = cellRect(i)
            if (r[3] > PH - MARGIN) return@forEachIndexed
            c.drawRect(r[0], r[1], r[2], r[3], line)
            c.drawText(ch, r[0] + 4f, r[1] + 12f, label)
        }

        doc.finishPage(page)
        val dir = File(ctx.getExternalFilesDir(null), "sheets")
        if (!dir.exists()) dir.mkdirs()
        val f = File(dir, "handwriting_sheet_$lang.pdf")
        f.outputStream().use { doc.writeTo(it) }
        doc.close()
        return f
    }
}
