package com.dualgyrox.controller

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), SensorEventListener {
    private lateinit var sensorManager: SensorManager
    private lateinit var gyroText: TextView
    private lateinit var usbText: TextView
    private lateinit var usbManager: UsbManager
    private var gyro: Sensor? = null
    private val permissionAction = "com.dualgyrox.controller.USB_PERMISSION"

    private val permissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != permissionAction) return
            val device = if (Build.VERSION.SDK_INT >= 33)
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
            else @Suppress("DEPRECATION") intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
            if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false) && device != null) {
                startAccessoryMode(device)
            } else {
                usbText.text = "USB permission was not granted."
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        usbManager = getSystemService(USB_SERVICE) as UsbManager
        gyro = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFF10131B.toInt())
        }
        fun add(value: String, size: Float, color: Int): TextView {
            return TextView(this).apply {
                text = value; textSize = size; setTextColor(color)
                gravity = Gravity.CENTER; setPadding(8, 10, 8, 10)
                root.addView(this)
            }
        }
        add("DUAL GYRO X", 28f, 0xFF28E0C0.toInt())
        add("CONTROLLER • LG PHONE", 14f, 0xFFFFFFFF.toInt())
        add(if (gyro == null) "GYROSCOPE NOT FOUND" else "GYROSCOPE READY", 18f, 0xFFFFFF55.toInt())
        gyroText = add("X 0.00   Y 0.00   Z 0.00 rad/s", 16f, 0xFFFFFFFF.toInt())
        usbText = add("USB: checking host connection…", 14f, 0xFFB9C0CC.toInt())
        root.addView(Button(this).apply {
            text = "CONNECT TO SAMSUNG"
            setOnClickListener { findSamsungAndStart() }
        })
        add("Connect the LG OTG adapter to the Samsung USB cable first.", 13f, 0xFFB9C0CC.toInt())
        setContentView(root)
        val filter = IntentFilter(permissionAction)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(permissionReceiver, filter, RECEIVER_NOT_EXPORTED)
        else @Suppress("DEPRECATION") registerReceiver(permissionReceiver, filter)
        findSamsungAndStart()
    }

    private fun findSamsungAndStart() {
        val devices = usbManager.deviceList.values
        if (devices.isEmpty()) {
            usbText.text = "No USB device visible to LG. Check OTG and cable."
            return
        }
        val device = devices.first()
        usbText.text = "USB device found: VID %04X / PID %04X. Requesting permission…".format(device.vendorId, device.productId)
        if (usbManager.hasPermission(device)) startAccessoryMode(device)
        else {
            val intent = PendingIntent.getBroadcast(this, 0, Intent(permissionAction).setPackage(packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            usbManager.requestPermission(device, intent)
        }
    }

    private fun startAccessoryMode(device: UsbDevice) {
        val connection: UsbDeviceConnection = usbManager.openDevice(device) ?: run {
            usbText.text = "Could not open USB device. Try reconnecting."
            return
        }
        try {
            val protocol = ByteArray(2)
            val result = connection.controlTransfer(0xC0, 51, 0, 0, protocol, 2, 1000)
            if (result < 0) {
                usbText.text = "USB device found, but it does not respond to Android Open Accessory mode."
                return
            }
            val version = (protocol[1].toInt() and 0xff shl 8) or (protocol[0].toInt() and 0xff)
            if (version < 1) {
                usbText.text = "Accessory protocol is not supported by the connected device."
                return
            }
            sendAoaString(connection, 0, "DUAL GYRO X")
            sendAoaString(connection, 1, "Dual Gyro X motion controller")
            sendAoaString(connection, 2, "LG gyro controller")
            sendAoaString(connection, 3, "1.0")
            sendAoaString(connection, 4, "https://github.com/quanom18-max/dual-gyro-x")
            sendAoaString(connection, 5, "LG-X42019")
            val started = connection.controlTransfer(0x40, 53, 0, 0, null, 0, 1000)
            usbText.text = if (started >= 0)
                "Accessory-mode request sent. Wait for Samsung to reconnect, then reopen Receiver."
            else "Accessory-mode request failed. Check cable/OTG support."
        } finally {
            connection.close()
        }
    }

    private fun sendAoaString(connection: UsbDeviceConnection, index: Int, value: String) {
        val bytes = (value + "\u0000").toByteArray(Charsets.UTF_8)
        connection.controlTransfer(0x40, 52, 0, index, bytes, bytes.size, 1000)
    }

    override fun onResume() {
        super.onResume()
        gyro?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }
    override fun onPause() {
        sensorManager.unregisterListener(this)
        super.onPause()
    }
    override fun onDestroy() {
        try { unregisterReceiver(permissionReceiver) } catch (_: Exception) {}
        super.onDestroy()
    }
    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_GYROSCOPE) {
            gyroText.text = String.format(Locale.US, "X %.2f   Y %.2f   Z %.2f rad/s",
                event.values[0], event.values[1], event.values[2])
        }
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
