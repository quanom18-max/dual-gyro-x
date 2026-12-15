package com.dualgyrox.controller

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private lateinit var gyroText: TextView
    private var gyro: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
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
        add("CONTROLLER • LG PHONE", 14f, 0xFFFFFFFF.toInt())
        add(if (gyro == null) "GYROSCOPE NOT FOUND" else "GYROSCOPE READY", 18f, 0xFFFFFF55.toInt())
        gyroText = TextView(this).apply {
            text = "X 0.00   Y 0.00   Z 0.00 rad/s"
            textSize = 16f; setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER; setPadding(8, 12, 8, 12)
        }
        root.addView(gyroText)
        add("USB link: not implemented yet", 14f, 0xFFB9C0CC.toInt())
        add("Swipe aim and customizable controls are planned next.", 14f, 0xFFB9C0CC.toInt())
        setContentView(root)
    }
    override fun onResume() {
        super.onResume()
        gyro?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }
    override fun onPause() {
        sensorManager.unregisterListener(this)
        super.onPause()
    }
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            gyroText.text = String.format(Locale.US, "X %.2f   Y %.2f   Z %.2f rad/s",
                event.values[0], event.values[1], event.values[2])
        }
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
