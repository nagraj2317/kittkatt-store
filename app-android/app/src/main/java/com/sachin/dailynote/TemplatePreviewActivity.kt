package com.sachin.dailynote

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class TemplatePreviewActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private val images = ArrayList<ImageView>()
    private var selectedCard: LinearLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_templates)
        prefs = Prefs(this)
        val box = findViewById<LinearLayout>(R.id.tplBox)
        val density = resources.displayMetrics.density

        for (i in Presets.list.indices) {
            val card = LinearLayout(this)
            card.orientation = LinearLayout.VERTICAL
            card.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).also { it.bottomMargin = (16 * density).toInt() }
            card.setBackgroundResource(if (prefs.template == i) R.drawable.bg_card_sel else R.drawable.bg_card)
            card.setPadding(12, 12, 12, 12)
            if (prefs.template == i) selectedCard = card

            val title = TextView(this)
            title.text = "${i + 1}. ${Presets.list[i].name}"
            title.textSize = 17f
            title.setTextColor(Color.parseColor("#241B22"))
            card.addView(title)

            val img = ImageView(this)
            img.layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (360 * density).toInt()
            )
            img.scaleType = ImageView.ScaleType.FIT_CENTER
            card.addView(img)
            images.add(img)

            val btn = Button(this)
            btn.text = if (prefs.template == i) "✓ Selected" else "Use this"
            btn.setBackgroundResource(R.drawable.bg_btn_primary)
            btn.setTextColor(Color.WHITE)
            val idx = i
            btn.setOnClickListener {
                prefs.template = idx
                android.widget.Toast.makeText(this, Presets.list[idx].name + " selected", android.widget.Toast.LENGTH_SHORT).show()
                recreate()
            }
            card.addView(btn)

            box.addView(card)
        }

        box.post {
            selectedCard?.let { c ->
                val sv = box.parent as? android.view.View
                if (sv != null) sv.requestChildFocus(c, c)
            }
        }

        Thread {
            for (i in Presets.list.indices) {
                val bmp = render(i, prefs.lang)
                runOnUiThread {
                    if (bmp != null) images[i].setImageBitmap(bmp)
                    else images[i].contentDescription = "preview failed"
                }
            }
        }.start()
    }

    private fun render(template: Int, lang: String): Bitmap? {
        return try {
            val e = PdfMaker.demo(template).copy(lang = lang)
            val f: File = PdfMaker.make(this, e)
            val pfd = ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)
            val r = PdfRenderer(pfd)
            val page = r.openPage(0)
            val scale = 1.2f
            val bmp = Bitmap.createBitmap(
                (page.width * scale).toInt(),
                (page.height * scale).toInt(),
                Bitmap.Config.ARGB_8888
            )
            bmp.eraseColor(Color.WHITE)
            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close(); r.close(); pfd.close()
            bmp
        } catch (ex: Exception) { null }
    }
}
