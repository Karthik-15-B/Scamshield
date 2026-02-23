package com.scamshield

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod

object ReactNativeHostProvider {
    var reactContext: ReactApplicationContext? = null
}

class RNNativeBridgeModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {
    init {
        ReactNativeHostProvider.reactContext = reactContext
    }

    override fun getName(): String {
        return "RNNativeBridge"
    }

    @ReactMethod
    fun ping() {
        // placeholder
    }
}

