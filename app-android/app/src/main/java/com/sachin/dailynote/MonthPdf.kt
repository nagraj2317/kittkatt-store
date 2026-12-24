package com.sachin.dailynote

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

object MonthPdf {

    fun label(monthKey: String): String = try {
        SimpleDateFormat("yyyy-MM", Locale.US).parse(monthKey)
            ?.let { SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(it) } ?: monthKey
    } catch (e: Exception) { monthKey }

    /** writes one PDF per month into Download/Daily Note App/<Month Year>/ and returns its uri */
    fun export(ctx: Context, date: String): Uri? {
        val key = date.substring(0, 7)
        val src = PdfMaker.buildMonth(ctx, key) ?: return null
        val name = "Daily Note - ${label(key)}.pdf"
        val folder = "Daily Note App/${label(key)}"

        if (Build.VERSION.SDK_INT >= 29) {
            val resolver = ctx.contentResolver
            val sel = "${MediaStore.Downloads.DISPLAY_NAME}=? AND ${MediaStore.Downloads.RELATIVE_PATH}=?"
            val args = arrayOf(name, "Download/$folder/")
            resolver.query(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Downloads._ID), sel, args, null)?.use { c ->
                while (c.moveToNext()) {
                    val id = c.getLong(0)
                    resolver.delete(ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id), null, null)
                }
            }
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "Download/$folder")
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            resolver.openOutputStream(uri)?.use { out -> src.inputStream().use { it.copyTo(out) } }
            return uri
        } else {
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), folder)
            if (!dir.exists()) dir.mkdirs()
            val out = File(dir, name)
            src.copyTo(out, overwrite = true)
            return Uri.fromFile(out)
        }
    }
}
