package org.apache.cordova;

import org.json.JSONArray;
import org.json.JSONObject;

/** Stub of the Cordova class. It keeps the status and the message. */
public class PluginResult {
    public enum Status {
        NO_RESULT, OK, CLASS_NOT_FOUND_EXCEPTION, ILLEGAL_ACCESS_EXCEPTION, INSTANTIATION_EXCEPTION,
        MALFORMED_URL_EXCEPTION, IO_EXCEPTION, INVALID_ACTION, JSON_EXCEPTION, ERROR
    }

    private final Status status;
    private String message;
    private boolean keepCallback;

    public PluginResult(Status status) {
        this.status = status;
    }

    public PluginResult(Status status, String message) {
        this.status = status;
        this.message = message;
    }

    public PluginResult(Status status, JSONObject message) {
        this.status = status;
        this.message = String.valueOf(message);
    }

    public PluginResult(Status status, JSONArray message) {
        this.status = status;
        this.message = String.valueOf(message);
    }

    public PluginResult(Status status, int message) {
        this.status = status;
        this.message = String.valueOf(message);
    }

    public PluginResult(Status status, boolean message) {
        this.status = status;
        this.message = String.valueOf(message);
    }

    public void setKeepCallback(boolean keepCallback) {
        this.keepCallback = keepCallback;
    }

    public boolean getKeepCallback() {
        return keepCallback;
    }

    public Status getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
