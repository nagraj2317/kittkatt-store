package com.sachin.dailynote

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider

class PdfViewerActivity : AppCompatActivity() {

    private var date: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdfviewer)
        Panchang.load(this)
        Festivals.load(this)

        date = intent.getStringExtra("date") ?: ""
        val title = findViewById<TextView>(R.id.pvTitle)
        title.text = "Daily Note · $date"

        findViewById<Button>(R.id.pvBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.pvEdit).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java).putExtra("edit_date", date))
            finish()
        }
        findViewById<Button>(R.id.pvShare).setOnClickListener { share() }

        show()
    }

    private fun show() {
        val img = findViewById<ImageView>(R.id.pvImage)
        val msg = findViewById<TextView>(R.id.pvMsg)
        try {
            val key = date.substring(0, 7)
            val f = PdfMaker.buildMonth(this, key)
            if (f == null) { msg.text = "No PDF for this month"; msg.visibility = View.VISIBLE; return }

            val entries = NoteDb(this).search("").filter { it.date.startsWith(key) }.sortedBy { it.date }
            val pageIndex = entries.indexOfFirst { it.date == date }.coerceAtLeast(0)

            val pfd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
            val r = PdfRenderer(pfd)
            val idx = pageIndex.coerceIn(0, r.pageCount - 1)
            val page = r.openPage(idx)
            val sc = 2.0f
            val bmp = Bitmap.createBitmap((page.width * sc).toInt(), (page.height * sc).toInt(), Bitmap.Config.ARGB_8888)
            bmp.eraseColor(Color.WHITE)
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            img.setImageBitmap(bmp)
            page.close(); r.close(); pfd.close()
        } catch (e: Exception) {
            msg.text = "Could not open the PDF"
            msg.visibility = View.VISIBLE
        }
    }

    private fun share() {
        try {
            val key = date.substring(0, 7)
            val f = PdfMaker.buildMonth(this, key) ?: return
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", f)
            val i = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(i, "Share PDF"))
        } catch (e: Exception) { }
    }
}
