package com.sachin.dailynote

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider

class CustomFontActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private lateinit var status: TextView
    private lateinit var langSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customfont)
        prefs = Prefs(this)
        status = findViewById(R.id.cfStatus)
        langSpinner = findViewById(R.id.cfLang)

        val codes = arrayOf("gu", "hi", "en")
        langSpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            arrayOf("ગુજરાતી", "हिन्दी", "English")
        )
        langSpinner.setSelection(codes.indexOf(prefs.lang).coerceAtLeast(0))

        findViewById<Button>(R.id.cfDownload).setOnClickListener {
            val lang = codes[langSpinner.selectedItemPosition]
            try {
                val f = FontSheet.make(this, lang)
                val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", f)
                val i = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(i, "Save or print the sheet"))
            } catch (ex: Exception) {
                Toast.makeText(this, "Could not make the sheet", Toast.LENGTH_LONG).show()
            }
        }

        findViewById<Button>(R.id.cfUpload).setOnClickListener {
            val i = Intent(Intent.ACTION_GET_CONTENT)
            i.type = "image/*"
            startActivityForResult(i, 21)
        }

        findViewById<Button>(R.id.cfClear).setOnClickListener {
            Glyphs.clear(this)
            refresh()
            Toast.makeText(this, "Custom font removed", Toast.LENGTH_SHORT).show()
        }

        refresh()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 21 && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            val codes = arrayOf("gu", "hi", "en")
            val lang = codes[langSpinner.selectedItemPosition]
            val n = Glyphs.cut(this, uri, lang)
            refresh()
            Toast.makeText(this, "$n letters saved", Toast.LENGTH_LONG).show()
        }
    }

    private fun refresh() {
        val n = Glyphs.count(this)
        status.text = if (n == 0)
            "No custom font yet. Download a sheet, write on it with a black pen, photograph it flat, then upload."
        else
            "$n letters saved. The Handwriting pamphlet will now use your own hand."
    }
}
