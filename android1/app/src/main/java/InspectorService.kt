package cds

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Rect
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Peringkat 1: hanya merakam struktur teks skrin aplikasi lain ke memori (tiada rangkaian, tiada fail).
 * Nombor panjang (8 digit atau lebih) ditutup dengan [NOMBOR] supaya nombor telefon tak terlepas.
 */
class InspectorService : AccessibilityService() {

    companion object {
        @Volatile var instance: InspectorService? = null
        @Volatile var recordUntil = 0L
        @Volatile var snaps = 0
        val log = StringBuilder()
        val packages = linkedSetOf<String>()
        private var lastAt = 0L
        private var lastHash = 0
        private val longDigits = Regex("\\d{8,}")

        fun start(seconds: Int) {
            synchronized(log) {
                log.setLength(0)
                packages.clear()
                snaps = 0
                lastHash = 0
                lastAt = 0L
            }
            recordUntil = SystemClock.elapsedRealtime() + seconds * 1000L
        }

        fun recording(): Boolean = SystemClock.elapsedRealtime() < recordUntil
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onInterrupt() {}

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !recording() || snaps >= 40) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastAt < 800) return
        val root = rootInActiveWindow ?: return
        val pkg = root.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui") return
        lastAt = now

        val sb = StringBuilder()
        walk(root, 0, sb)
        val text = longDigits.replace(sb.toString(), "[NOMBOR]")
        val h = text.hashCode()
        if (h == lastHash) return
        lastHash = h

        synchronized(log) {
            snaps++
            packages.add(pkg)
            log.append("=== #").append(snaps).append(' ')
                .append(SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()))
                .append(" paket=").append(pkg).append(" ===\n")
                .append(text).append('\n')
        }
    }

    private fun walk(n: AccessibilityNodeInfo, depth: Int, sb: StringBuilder) {
        if (depth > 40 || sb.length > 60000) return
        val r = Rect()
        n.getBoundsInScreen(r)
        sb.append("  ".repeat(depth))
            .append('[').append(n.className?.toString()?.substringAfterLast('.') ?: "?").append(']')
        n.text?.let { sb.append(" t=\"").append(clean(it)).append('"') }
        n.contentDescription?.let { sb.append(" d=\"").append(clean(it)).append('"') }
        n.viewIdResourceName?.let { sb.append(" id=").append(it) }
        sb.append(" @").append(r.left).append(',').append(r.top).append(',').append(r.right).append(',').append(r.bottom)
        if (n.isClickable) sb.append(" click")
        sb.append('\n')
        for (i in 0 until n.childCount) {
            val c = n.getChild(i) ?: continue
            walk(c, depth + 1, sb)
        }
    }

    private fun clean(s: CharSequence): String = s.toString().replace("\n", " / ").replace("\"", "'")
}
