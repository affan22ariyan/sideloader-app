package com.example.devicelocker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.*

class SimStateReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val id = c.getSharedPreferences("lock", Context.MODE_PRIVATE).getString("id", "") ?: return
        val telephony = c.getSystemService(Context.TELEPHONY_SERVICE) as android.telephony.TelephonyManager
        val sim = telephony.simSerialNumber ?: return
        CoroutineScope(Dispatchers.IO).launch {
            Firebase.firestore.document("devices/$id").update(
                "simSerial", sim,
                "locked", true
            )
        }
    }
}