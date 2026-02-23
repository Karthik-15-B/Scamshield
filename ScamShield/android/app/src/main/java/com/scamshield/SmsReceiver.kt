package com.scamshield

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.SmsMessage
import com.facebook.react.bridge.Arguments
import com.facebook.react.modules.core.DeviceEventManagerModule

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val bundle: Bundle? = intent.extras
        try {
            if (bundle != null) {
                val pdus = bundle["pdus"] as Array<*>
                for (pdu in pdus) {
                    val msg = SmsMessage.createFromPdu(pdu as ByteArray)
                    val from = msg.originatingAddress ?: ""
                    val body = msg.messageBody ?: ""
                    // send event to React Native
                    val params = Arguments.createMap()
                    params.putString("from", from)
                    params.putString("body", body)
                    val reactContext = ReactNativeHostProvider.reactContext
                    reactContext?.getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
                        ?.emit("onSmsReceived", params)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

