package com.sachin.dailynote

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class TemplatePreviewActivity : AppCompatActivity() {

    private val names = arrayOf("Morning Post", "Grid Notebook", "Ledger")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_templates)
        val prefs = Prefs(this)
        val box = findViewById<LinearLayout>(R.id.tplBox)

        for (t in names.indices) {
            val card = LinearLayout(this)
            card.orientation = LinearLayout.VERTICAL
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = (18 * resources.displayMetrics.density).toInt()
            card.layoutParams = lp
            card.setBackgroundResource(R.drawable.bg_card)
            card.setPadding(14, 14, 14, 14)

            val title = TextView(this)
            title.text = names[t]
            title.textSize = 18f
            title.setTextColor(Color.parseColor("#241B22"))
            card.addView(title)

            val img = ImageView(this)
            val bmp = render(t, prefs.lang)
            if (bmp != null) {
                img.setImageBitmap(bmp)
                img.adjustViewBounds = true
                img.scaleType = ImageView.ScaleType.FIT_CENTER
                img.layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (420 * resources.displayMetrics.density).toInt()
                )
            }
            card.addView(img)

            val btn = Button(this)
            btn.text = if (prefs.template == t) "Selected" else "Use this"
            btn.setBackgroundResource(R.drawable.bg_btn_primary)
            btn.setTextColor(Color.WHITE)
            btn.setOnClickListener {
                prefs.template = t
                Toast.makeText(this, names[t] + " selected", Toast.LENGTH_SHORT).show()
                recreate()
            }
            card.addView(btn)

            box.addView(card)
        }
    }

    private fun render(template: Int, lang: String): Bitmap? {
        return try {
            val e = PdfMaker.demo(template).copy(lang = lang)
            val f: File = PdfMaker.make(this, e)
            val pfd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
            val r = PdfRenderer(pfd)
            val page = r.openPage(0)
            val scale = 1.6f
            val bmp = Bitmap.createBitmap(
                (page.width * scale).toInt(),
                (page.height * scale).toInt(),
                Bitmap.Config.ARGB_8888
            )
            bmp.eraseColor(Color.WHITE)
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close(); r.close(); pfd.close()
            bmp
        } catch (ex: Exception) {
            null
        }
    }
}
