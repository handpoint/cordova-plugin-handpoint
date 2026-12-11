package org.apache.cordova;

import android.content.Context;

/** Stub of the Cordova interface. */
public interface CordovaWebView {
    Context getContext();

    void loadUrl(String url);

    void sendJavascript(String statememt);
}
