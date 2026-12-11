package org.apache.cordova;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import java.util.concurrent.ExecutorService;

/** Stub of the Cordova interface. */
public interface CordovaInterface {
    void startActivityForResult(CordovaPlugin command, Intent intent, int requestCode);

    void setActivityResultCallback(CordovaPlugin plugin);

    Activity getActivity();

    Context getContext();

    ExecutorService getThreadPool();

    void requestPermission(CordovaPlugin plugin, int requestCode, String permission);

    boolean hasPermission(String permission);
}
