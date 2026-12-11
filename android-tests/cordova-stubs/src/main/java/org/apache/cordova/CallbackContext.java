package org.apache.cordova;

import org.json.JSONArray;
import org.json.JSONObject;

/** Stub of the Cordova class. It records nothing. A test class that needs to read the replies must extend it. */
public class CallbackContext {
    public CallbackContext(String callbackId, CordovaWebView webView) {
    }

    public void sendPluginResult(PluginResult pluginResult) {
    }

    public void success() {
    }

    public void success(String message) {
    }

    public void success(JSONObject message) {
    }

    public void success(JSONArray message) {
    }

    public void success(int message) {
    }

    public void error(String message) {
    }

    public void error(JSONObject message) {
    }

    public void error(int message) {
    }
}
