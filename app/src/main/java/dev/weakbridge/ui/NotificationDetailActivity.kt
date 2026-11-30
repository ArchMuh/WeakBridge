package dev.weakbridge.ui

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import dev.weakbridge.service.BridgeForegroundService

/** Shows the full text of one mirrored iPhone notification and its iOS-provided actions. */
class NotificationDetailActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uid = intent.getLongExtra("uid", -1)
        val token = intent.getStringExtra("session")
        val hidden = intent.getBooleanExtra("hidden", false)
        val pad = (resources.displayMetrics.density * 16).toInt()
        val root =
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(pad, pad * 2, pad, pad * 2)
                setBackgroundColor(Color.BLACK)
            }
        fun text(value: String?, size: Float, color: Int, bold: Boolean = false) {
            if (value.isNullOrBlank()) return
            root.addView(
                TextView(this).apply {
                    text = value
                    textSize = size
                    setTextColor(color)
                    gravity = Gravity.CENTER_HORIZONTAL
                    if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
                },
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ),
            )
        }
        text(intent.getStringExtra("app"), 12f, Color.LTGRAY)
        if (hidden) {
            text("Content hidden in settings", 14f, Color.WHITE)
        } else {
            text(intent.getStringExtra("title"), 16f, Color.WHITE, true)
            text(intent.getStringExtra("subtitle"), 14f, Color.WHITE)
            text(intent.getStringExtra("message"), 14f, Color.WHITE)
            fun action(label: String?, positive: Boolean) {
                if (label.isNullOrBlank()) return
                root.addView(
                    Button(this).apply {
                        text = label
                        setOnClickListener {
                            BridgeForegroundService.active?.notificationAction(token, uid, positive)
                            finish()
                        }
                    }
                )
            }
            action(intent.getStringExtra("positive"), true)
            action(intent.getStringExtra("negative"), false)
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
