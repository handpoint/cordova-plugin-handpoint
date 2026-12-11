package org.apache.cordova;

import android.content.Intent;
import org.json.JSONArray;
import org.json.JSONException;

/** Stub of the Cordova base class of every plugin. */
public class CordovaPlugin {
    public CordovaWebView webView;
    public CordovaInterface cordova;

    public void initialize(CordovaInterface cordova, CordovaWebView webView) {
        this.cordova = cordova;
        this.webView = webView;
    }

    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        return false;
    }

    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
    }

    public void onRequestPermissionResult(int requestCode, String[] permissions, int[] grantResults) throws JSONException {
    }

    public void onDestroy() {
    }
}
