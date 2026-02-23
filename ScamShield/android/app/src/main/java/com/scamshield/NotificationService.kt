package com.scamshield

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.facebook.react.bridge.Arguments
import com.facebook.react.modules.core.DeviceEventManagerModule

class NotificationService : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try {
            val pkg = sbn.packageName ?: ""
            if (pkg == applicationContext.packageName) return

            val extras = sbn.notification.extras
            val text = (extras.getCharSequence("android.text") ?: "").toString()
            val title = (extras.getCharSequence("android.title") ?: "").toString()

            val params = Arguments.createMap()
            params.putString("package", pkg)
            params.putString("title", title)
            params.putString("text", text)

            val reactContext = ReactNativeHostProvider.reactContext
            reactContext?.getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
                ?.emit("onNotificationPosted", params)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

