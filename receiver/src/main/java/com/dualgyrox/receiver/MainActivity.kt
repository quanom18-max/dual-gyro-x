package com.dualgyrox.receiver

import android.app.Activity
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val manager = getSystemService(USB_SERVICE) as UsbManager
        val accessory = manager.accessoryList?.firstOrNull()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFF10131B.toInt())
        }
        fun add(value: String, size: Float, color: Int) {
            root.addView(TextView(this).apply {
                text = value; textSize = size; setTextColor(color)
                gravity = Gravity.CENTER; setPadding(8, 12, 8, 12)
            })
        }
        add("DUAL GYRO X", 28f, 0xFF28E0C0.toInt())
        add("RECEIVER • SAMSUNG A16", 14f, 0xFFFFFFFF.toInt())
        if (accessory == null) {
            add("NO USB ACCESSORY DETECTED", 18f, 0xFFFFFF55.toInt())
            add("A cable alone does not guarantee Android accessory mode.", 14f, 0xFFB9C0CC.toInt())
            add("Next: verify host role and accessory-mode support on both phones.", 14f, 0xFFB9C0CC.toInt())
        } else {
            add("USB ACCESSORY FOUND", 18f, 0xFF28E0C0.toInt())
            add("Manufacturer: ${accessory.manufacturer ?: "Unknown"}", 14f, 0xFFFFFFFF.toInt())
            add("Model: ${accessory.model ?: "Unknown"}", 14f, 0xFFFFFFFF.toInt())
            add("Data streaming and game input are not implemented yet.", 14f, 0xFFB9C0CC.toInt())
        }
        setContentView(root)
    }
}
