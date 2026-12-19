package cds

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Mod diagnostik (peringkat 1): merekod semua event tetingkap dan snapshot teks
 * setiap 1 saat, dengan nama pakej. Tiada rangkaian, tiada fail.
 * Nombor 8 digit atau lebih ditutup dengan [NOMBOR].
 */
class InspectorService : AccessibilityService() {

    companion object {
        @Volatile var instance: InspectorService? = null
        @Volatile var recordUntil = 0L
        @Volatile var snaps = 0
        @Volatile var events = 0
        val log = StringBuilder()
        val eventsByPkg = linkedMapOf<String, Int>()
        val snapPkgs = linkedSetOf<String>()
        private val longDigits = Regex("\\d{8,}")
        private const val MAX_SNAPS = 150

        fun start(seconds: Int) {
            synchronized(log) {
                log.setLength(0)
                eventsByPkg.clear()
                snapPkgs.clear()
                snaps = 0
                events = 0
            }
            recordUntil = SystemClock.elapsedRealtime() + seconds * 1000L
        }

        fun recording(): Boolean = SystemClock.elapsedRealtime() < recordUntil
    }

    private val handler = Handler(Looper.getMainLooper())
    private var lastHash = 0

    private val ticker = object : Runnable {
        override fun run() {
            if (recording()) captureActive("tick")
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        handler.post(ticker)
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        handler.removeCallbacks(ticker)
        return super.onUnbind(intent)
    }

    override fun onInterrupt() {}

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !recording()) return
        val pkg = event.packageName?.toString() ?: "?"
        if (pkg == packageName) return
        synchronized(log) {
            events++
            eventsByPkg[pkg] = (eventsByPkg[pkg] ?: 0) + 1
            log.append("# event ")
                .append(SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()))
                .append(' ').append(AccessibilityEvent.eventTypeToString(event.eventType))
                .append(" paket=").append(pkg).append('\n')
        }
        captureActive("event")
    }

    private fun captureActive(reason: String) {
        if (snaps >= MAX_SNAPS) return
        val root = rootInActiveWindow ?: return
        val pkg = root.packageName?.toString() ?: "?"
        if (pkg == packageName) return
        val sb = StringBuilder()
        walk(root, 0, sb)
        val text = longDigits.replace(sb.toString(), "[NOMBOR]")
        val h = (pkg + text).hashCode()
        if (h == lastHash) return
        lastHash = h
        synchronized(log) {
            snaps++
            snapPkgs.add(pkg)
            log.append("=== #").append(snaps).append(' ')
                .append(SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()))
                .append(" [").append(reason).append("] paket=").append(pkg).append(" ===\n")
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
Displaying InspectorService.kt.
