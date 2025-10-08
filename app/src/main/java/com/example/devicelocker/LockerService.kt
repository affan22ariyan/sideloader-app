package com.example.devicelocker

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.*

class LockerService : Service() {
    private val scope = CoroutineScope(Dispatchers.IO)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotif()
        scope.launch {
            while (isActive) {
                val id = getSharedPreferences("lock", MODE_PRIVATE).getString("id", "") ?: ""
                val doc = Firebase.firestore.document("devices/$id").get().await()
                val locked = doc.getBoolean("locked") == true
                if (locked) {
                    startActivity(LockOverlayActivity.intent(this@LockerService)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } else {
                    sendBroadcast(Intent("com.example.devicelocker.UNLOCK"))
                }
                delay(60_000)
            }
        }
        return START_STICKY
    }
    private fun createNotif() {
        val chan = NotificationChannel("ls", "Locker", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(chan)
        startForeground(101, NotificationCompat.Builder(this, "ls")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("EMI locker active")
            .build())
    }
    override fun onBind(i: Intent?) = null
}