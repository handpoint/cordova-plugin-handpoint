package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.PluginResult;

/** Keeps each reply that the plugin sends to the JavaScript side. */
final class RecordingCallbackContext extends CallbackContext {
  final List<PluginResult> results = new ArrayList<>();

  RecordingCallbackContext() {
    super("test-callback", null);
  }

  @Override
  public void sendPluginResult(PluginResult pluginResult) {
    results.add(pluginResult);
  }

  PluginResult only() {
    assertEquals(1, results.size());
    return results.get(0);
  }

  /** The text of a success or error reply. The plugin sends it as a JSON string, so it has quotes. */
  void assertSuccess(String message) {
    PluginResult result = only();
    assertEquals(PluginResult.Status.OK.ordinal(), result.getStatus());
    assertEquals("\"" + message + "\"", result.getMessage());
  }

  void assertError(String message) {
    PluginResult result = only();
    assertEquals(PluginResult.Status.ERROR.ordinal(), result.getStatus());
    assertEquals("\"" + message + "\"", result.getMessage());
  }
}
