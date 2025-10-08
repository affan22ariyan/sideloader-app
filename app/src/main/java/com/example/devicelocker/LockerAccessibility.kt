package com.example.devicelocker

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class LockerAccessibility : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val txt = event.text.toString().lowercase()
        if (txt.contains("erase") || txt.contains("factory") || txt.contains("reset")) {
            performGlobalAction(GLOBAL_ACTION_HOME)
            startActivity(LockOverlayActivity.intent(this).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
    override fun onInterrupt() {}
}