package com.sachin.dailynote

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        val prefs = Prefs(this)

        val rg = findViewById<RadioGroup>(R.id.langGroup)
        val codes = arrayOf("gu", "hi", "en")
        val names = arrayOf("ગુજરાતી", "हिन्दी", "English")
        for (i in codes.indices) {
            val rb = RadioButton(this)
            rb.text = names[i]
            rb.id = 2000 + i
            rg.addView(rb)
            if (codes[i] == prefs.lang) rb.isChecked = true
        }

        val btnTime = findViewById<Button>(R.id.btnTime)
        btnTime.text = String.format("%02d:%02d", prefs.hour, prefs.minute)
        btnTime.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                prefs.hour = h; prefs.minute = m
                btnTime.text = String.format("%02d:%02d", h, m)
                AlarmScheduler.schedule(this)
            }, prefs.hour, prefs.minute, true).show()
        }

        val sp = findViewById<Spinner>(R.id.tplSpinner)
        sp.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item,
            Presets.list.map { it.name }.toTypedArray()
        )
        sp.setSelection(prefs.template)

        findViewById<Button>(R.id.btnCustomFont).setOnClickListener {
            startActivity(Intent(this, CustomFontActivity::class.java))
        }

        findViewById<Button>(R.id.btnPreview).setOnClickListener {
            startActivity(Intent(this, TemplatePreviewActivity::class.java))
        }

        findViewById<Button>(R.id.btnPerm).setOnClickListener {
            startActivity(Intent(this, PermissionsActivity::class.java))
        }

        findViewById<Button>(R.id.btnTest).setOnClickListener {
            AlarmScheduler.scheduleIn(this, 0)
            Toast.makeText(this, "Alarm in 10 seconds. Lock the screen now.", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnFolder).setOnClickListener {
            val i = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            startActivityForResult(i, 31)
        }

        findViewById<Button>(R.id.btnHelp).setOnClickListener {
            val msg = """
# Heading          → big coloured title
## Sub heading     → smaller bold line
- point            → bullet with a dot
> quote            → indented, slanted line
(empty line)       → a gap between paragraphs
( )                → brackets stay exactly as typed
1. first           → numbered line stays as typed
            """.trimIndent()
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("How to format your note")
                .setMessage(msg)
                .setPositiveButton("Got it", null)
                .show()
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val idx = rg.checkedRadioButtonId - 2000
            if (idx in codes.indices) prefs.lang = codes[idx]
            prefs.template = sp.selectedItemPosition
            AlarmScheduler.schedule(this)
            finish()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 31 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            Backup.takePermission(this, uri)
            if (NoteDb(this).count() == 0 && Backup.hasBackup(this)) {
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Old notes found")
                    .setMessage("This folder has an older backup. Bring those notes into the app?")
                    .setPositiveButton("Yes, restore") { _, _ ->
                        val n = Backup.import(this)
                        Toast.makeText(this, "$n notes restored", Toast.LENGTH_LONG).show()
                    }
                    .setNegativeButton("No", null)
                    .show()
            } else {
                Backup.export(this)
                Toast.makeText(this, "Folder saved. Your notes will be copied there.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
