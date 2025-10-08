package com.example.devicelocker

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var admin: ComponentName
    private val adminLauncher = registerForActivityResult(StartActivityForResult()) {
        if (isAdminActive()) proceedOverlay() else toast("Please activate")
    }
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_main)
        admin = ComponentName(this, LockerAdmin::class.java)
        findViewById<Button>(R.id.btnAdmin).setOnClickListener { requestAdmin() }
        findViewById<Button>(R.id.btnOverlay).setOnClickListener { requestOverlay() }
        findViewById<Button>(R.id.btnAccessibility).setOnClickListener { openAccessibility() }
        // hidden retailer toggles (5-tap logo)
        var taps = 0
        findViewById<androidx.appcompat.widget.AppCompatImageView>(R.id.logo).setOnClickListener {
            taps++
            if (taps == 5) {
                findViewById<Button>(R.id.btnUsb).visibility = Button.VISIBLE
                findViewById<Button>(R.id.btnWifi).visibility = Button.VISIBLE
            }
        }
        findViewById<Button>(R.id.btnUsb).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val mgr = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
                mgr.setUsbDataSignalingEnabled(admin, false)
                toast("USB disabled")
            }
        }
        findViewById<Button>(R.id.btnWifi).setOnClickListener {
            val mgr = getSystemService(WIFI_SERVICE) as android.net.wifi.WifiManager
            mgr.isWifiEnabled = false
            toast("Wi-Fi disabled")
        }
        // store Android-ID once
        val id = android.provider.Settings.Secure.getString(contentResolver, android.provider.Settings.Secure.ANDROID_ID)
        getSharedPreferences("lock", MODE_PRIVATE).edit().putString("id", id).apply()
        // create device doc
        Firebase.firestore.document("devices/$id").set(mapOf("imei" to id, "locked" to false))
    }
    private fun requestAdmin() {
        val i = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
        adminLauncher.launch(i)
    }
    private fun proceedOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        } else proceedAccessibility()
    }
    private fun proceedAccessibility() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }
    private fun openAccessibility() = proceedAccessibility()
    private fun isAdminActive(): Boolean {
        val mgr = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        return mgr.isAdminActive(admin)
    }
    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}