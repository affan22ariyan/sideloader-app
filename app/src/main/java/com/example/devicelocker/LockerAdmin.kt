package com.example.devicelocker

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

class LockerAdmin : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        val mgr = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val who = ComponentName(context, LockerAdmin::class.java)
        mgr.setUserRestriction(who, UserManager.DISALLOW_FACTORY_RESET, true)
        mgr.setSafeModeDisabled(who, true)
    }
}