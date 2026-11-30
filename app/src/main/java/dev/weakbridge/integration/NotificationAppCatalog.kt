package dev.weakbridge.integration

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import dev.weakbridge.R

/** Names only; category glyphs are drawn locally and do not use third-party logo assets. */
object NotificationAppCatalog {
    data class App(val id: String, val name: String)

    val knownApps =
        listOf(
            App("com.apple.MobileSMS", "Messages"),
            App("com.apple.mobilephone", "Phone"),
            App("com.apple.mobilemail", "Mail"),
            App("com.apple.mobilecal", "Calendar"),
            App("com.apple.reminders", "Reminders"),
            App("com.apple.facetime", "FaceTime"),
            App("com.apple.Maps", "Maps"),
            App("com.apple.Health", "Health"),
            App("com.apple.Music", "Music"),
            App("com.apple.mobilenotes", "Notes"),
            App("net.whatsapp.WhatsApp", "WhatsApp"),
            App("ph.telegra.Telegraph", "Telegram"),
            App("com.hammerandchisel.discord", "Discord"),
            App("com.facebook.Messenger", "Messenger"),
            App("com.burbn.instagram", "Instagram"),
            App("com.google.Gmail", "Gmail"),
            App("com.microsoft.Office.Outlook", "Outlook"),
            App("com.tinyspeck.chatlyio", "Slack"),
            App("com.microsoft.skype.teams", "Teams"),
            App("com.spotify.client", "Spotify"),
        )
    private val names = knownApps.associate { it.id to it.name }

    fun displayName(appId: String, ancsName: String? = null): String =
        ancsName?.takeIf { it.isNotBlank() }
            ?: names[appId]
            ?: appId.substringAfterLast('.').ifBlank { "iPhone" }

    fun icon(category: Int): Int =
        when (category) {
            1,
            2,
            3 -> R.drawable.ic_notification_call
            5 -> R.drawable.ic_notification_calendar
            6 -> R.drawable.ic_notification_mail
            8 -> R.drawable.ic_notification_health
            10 -> R.drawable.ic_notification_location
            11 -> R.drawable.ic_notification_music
            else -> R.drawable.ic_notification_message
        }

    private val colors =
        mapOf(
            "net.whatsapp.WhatsApp" to 0xFF25D366.toInt(),
            "net.whatsapp.WhatsApp.SMB" to 0xFF25D366.toInt(),
            "ph.telegra.Telegraph" to 0xFF2AABEE.toInt(),
            "com.apple.MobileSMS" to 0xFF34C759.toInt(),
            "com.apple.mobilephone" to 0xFF34C759.toInt(),
            "com.apple.facetime" to 0xFF34C759.toInt(),
            "com.apple.mobilemail" to 0xFF1E88E5.toInt(),
            "com.apple.mobilecal" to 0xFFFF3B30.toInt(),
            "com.burbn.instagram" to 0xFFE1306C.toInt(),
            "com.facebook.Messenger" to 0xFF0A7CFF.toInt(),
            "com.hammerandchisel.discord" to 0xFF5865F2.toInt(),
            "com.google.Gmail" to 0xFFEA4335.toInt(),
            "com.microsoft.Office.Outlook" to 0xFF0078D4.toInt(),
            "com.tinyspeck.chatlyio" to 0xFF4A154B.toInt(),
            "com.microsoft.skype.teams" to 0xFF6264A7.toInt(),
            "com.spotify.client" to 0xFF1DB954.toInt(),
        )

    fun color(appId: String): Int =
        colors[appId]
            ?: Color.HSVToColor(floatArrayOf((appId.hashCode().toLong() and 0x7fffffff).toInt() % 360 * 1f, 0.55f, 0.75f))

    private val badges = HashMap<String, Bitmap>()

    /** A simple colored badge with the app's initial. These are not the real app logos. */
    fun badge(appId: String, appName: String): Bitmap =
        badges.getOrPut(appId) {
            val size = 96
            val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.color = color(appId)
            c.drawCircle(size / 2f, size / 2f, size / 2f, p)
            p.color = Color.WHITE
            p.typeface = Typeface.DEFAULT_BOLD
            p.textSize = size * 0.5f
            p.textAlign = Paint.Align.CENTER
            val letter = appName.trim().take(1).uppercase().ifBlank { "i" }
            c.drawText(letter, size / 2f, size / 2f - (p.descent() + p.ascent()) / 2f, p)
            bmp
        }
}
