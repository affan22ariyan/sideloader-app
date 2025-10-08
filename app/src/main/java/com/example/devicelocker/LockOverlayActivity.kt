package com.example.devicelocker

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Button
import android.os.Vibrator
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.*

class LockOverlayActivity : Activity() {
    private val scope = CoroutineScope(Dispatchers.Main)
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_lock_overlay)
        window.setLayout(-1, -1)   // full screen
        findViewById<Button>(R.id.btnUnlock).setOnClickListener {
            val pin = findViewById<EditText>(R.id.etPin).text.toString()
            val id = getSharedPreferences("lock", MODE_PRIVATE).getString("id", "") ?: ""
            scope.launch {
                val doc = Firebase.firestore.document("devices/$id").get().await()
                if (doc.getString("lockCode") == pin) {
                    Firebase.firestore.document("devices/$id").update("locked", false)
                    finish()
                } else {
                    (getSystemService(VIBRATOR_SERVICE) as Vibrator).vibrate(500)
                }
            }
        }
    }
    override fun onBackPressed() = Unit // consume
    companion object {
        fun intent(c: Context) = Intent(c, LockOverlayActivity::class.java)
    }
}