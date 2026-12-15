package com.sachin.dailynote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object Glyphs {

    private fun dir(ctx: Context): File {
        val d = File(ctx.filesDir, "glyphs")
        if (!d.exists()) d.mkdirs()
        return d
    }

    fun count(ctx: Context): Int = dir(ctx).listFiles { f -> f.extension == "png" }?.size ?: 0

    fun clear(ctx: Context) {
        dir(ctx).listFiles()?.forEach { it.delete() }
    }

    fun glyph(ctx: Context, ch: String): Bitmap? {
        val f = File(dir(ctx), "${ch.codePointAt(0)}.png")
        if (!f.exists()) return null
        return BitmapFactory.decodeFile(f.absolutePath)
    }

    fun cut(ctx: Context, uri: Uri, lang: String): Int {
        val src = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return 0
        val chars = Charsets.forLang(lang)
        val scale = minOf(FontSheet.PW.toFloat() / src.width, FontSheet.PH.toFloat() / src.height)
        val w = (src.width * scale).toInt()
        val h = (src.height * scale).toInt()
        val fitted = Bitmap.createScaledBitmap(src, w, h, true)

        val offX = (FontSheet.PW - w) / 2
        val offY = (FontSheet.PH - h) / 2

        clear(ctx)
        var made = 0
        chars.forEachIndexed { i, ch ->
            val r = FontSheet.cellRect(i)
            if (r[3] > FontSheet.PH - FontSheet.MARGIN) return@forEachIndexed
            val x0 = (r[0] + offX).toInt().coerceIn(0, w - 1)
            val y0 = (r[1] + offY).toInt().coerceIn(0, h - 1)
            val x1 = (r[2] + offX).toInt().coerceIn(1, w)
            val y1 = (r[3] + offY).toInt().coerceIn(1, h)
            if (x1 - x0 < 6 || y1 - y0 < 6) return@forEachIndexed
            val cell = Bitmap.createBitmap(fitted, x0, y0, x1 - x0, y1 - y0)
            val f = File(dir(ctx), "${ch.codePointAt(0)}.png")
            FileOutputStream(f).use { cell.compress(Bitmap.CompressFormat.PNG, 100, it) }
            made++
        }
        return made
    }
}
