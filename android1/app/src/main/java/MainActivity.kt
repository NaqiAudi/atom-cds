package cds

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var preview: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.setPadding(pad, pad, pad, pad)

        fun tv(s: String, size: Float = 15f): TextView {
            val t = TextView(this)
            t.text = s
            t.textSize = size
            t.setPadding(0, pad / 2, 0, pad / 2)
            return t
        }
        fun btn(s: String, f: () -> Unit): Button {
            val b = Button(this)
            b.text = s
            b.setOnClickListener { f() }
            return b
        }

        col.addView(tv("Atom CDS Inspector (diagnostik, peringkat 1)", 20f))
        col.addView(tv(
            "Merekod teks skrin app semasa ke memori telefon sahaja. Tiada data dihantar. " +
            "Gunakan troli ujian sahaja, bukan skrin yang ada nama atau nombor pelanggan."
        ))
        col.addView(btn("1. Buka tetapan Accessibility") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        col.addView(btn("2. Mula rakam (40 saat)") {
            if (InspectorService.instance == null) {
                toast("Aktifkan Atom CDS Inspector dalam Accessibility dulu")
            } else {
                InspectorService.start(40)
                toast("Rakam bermula. Tekan Home, buka PosPro, tambah item, tunggu 40 saat.")
            }
        })
        col.addView(btn("3. Semak rakaman") { refresh() })
        col.addView(btn("4. Kongsi rakaman") { share() })

        status = tv("")
        preview = tv("", 11f)
        preview.typeface = android.graphics.Typeface.MONOSPACE
        col.addView(status)
        col.addView(preview)

        val sv = ScrollView(this)
        sv.addView(col)
        setContentView(sv)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()

    private fun refresh() {
        val on = InspectorService.instance != null
        var sc = 0
        var ec = 0
        var pk = ""
        var body = ""
        synchronized(InspectorService.log) {
            sc = InspectorService.snaps
            ec = InspectorService.events
            pk = InspectorService.eventsByPkg.entries.joinToString("\n") { "  " + it.key + " = " + it.value }
            body = InspectorService.log.toString()
        }
        status.text = "Perkhidmatan: " + (if (on) "AKTIF" else "BELUM AKTIF") +
            "\nRakaman: " + (if (InspectorService.recording()) "sedang merakam" else "tidak merakam") +
            "\nEvent diterima: " + ec +
            "\nSnapshot: " + sc +
            "\nPakej (event):\n" + (if (pk.isEmpty()) "  -" else pk)
        preview.text = if (body.length > 6000)
            body.take(6000) + "\n... (dipotong, guna Kongsi untuk yang penuh)"
        else body
    }

    private fun share() {
        val body = synchronized(InspectorService.log) { InspectorService.log.toString() }
        if (body.isEmpty()) {
            toast("Tiada rakaman lagi")
            return
        }
        val i = Intent(Intent.ACTION_SEND)
        i.type = "text/plain"
        i.putExtra(Intent.EXTRA_SUBJECT, "Rakaman skrin POS (diagnostik)")
        i.putExtra(Intent.EXTRA_TEXT, body.take(150000))
        startActivity(Intent.createChooser(i, "Kongsi rakaman"))
    }
}
Displaying InspectorService.kt.
