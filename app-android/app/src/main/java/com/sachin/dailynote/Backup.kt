package com.sachin.dailynote

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import org.json.JSONArray
import org.json.JSONObject

object Backup {

    const val FILE = "daily_note_backup.json"

    fun folder(ctx: Context): DocumentFile? {
        val uri = Prefs(ctx).folderUri
        if (uri.isBlank()) return null
        return try {
            DocumentFile.fromTreeUri(ctx, Uri.parse(uri))
        } catch (e: Exception) { null }
    }

    fun hasBackup(ctx: Context): Boolean = folder(ctx)?.findFile(FILE)?.exists() == true

    fun export(ctx: Context) {
        val dir = folder(ctx) ?: return
        val db = NoteDb(ctx)
        val arr = JSONArray()
        for (e in db.search("")) {
            val o = JSONObject()
            o.put("date", e.date); o.put("lang", e.lang)
            o.put("main", e.main); o.put("idea", e.idea)
            o.put("joke", e.joke); o.put("extra", e.extra)
            o.put("template", e.template); o.put("photo", e.photo)
            arr.put(o)
        }
        val existing = dir.findFile(FILE)
        if (existing != null) existing.delete()
        val f = dir.createFile("application/json", FILE) ?: return
        ctx.contentResolver.openOutputStream(f.uri)?.use { it.write(arr.toString().toByteArray()) }
    }

    /** returns how many entries were added */
    fun import(ctx: Context): Int {
        val dir = folder(ctx) ?: return 0
        val f = dir.findFile(FILE) ?: return 0
        val text = ctx.contentResolver.openInputStream(f.uri)?.bufferedReader()?.use { it.readText() } ?: return 0
        val db = NoteDb(ctx)
        var added = 0
        try {
            val arr = JSONArray(text)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val date = o.optString("date")
                if (date.isBlank()) continue
                if (db.byDate(date) != null) continue
                db.save(
                    Entry(
                        0, date, o.optString("lang", "gu"),
                        o.optString("main"), o.optString("idea"),
                        o.optString("joke"), o.optString("extra"),
                        o.optInt("template", 0),
                        o.optString("photo", "")
                    )
                )
                added++
            }
        } catch (e: Exception) { return added }
        return added
    }

    fun takePermission(ctx: Context, uri: Uri) {
        try {
            ctx.contentResolver.takePersistableUriPermission(
                uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (e: Exception) { }
        Prefs(ctx).folderUri = uri.toString()
    }
}
