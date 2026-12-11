package com.handpoint.cordova.json;

import com.handpoint.api.HandpointCredentials;
import com.handpoint.api.Settings;
import org.json.JSONException;
import org.json.JSONObject;

/** Reads the parameters of the setup call of the JavaScript API. A missing or unreadable key gives its default. */
public final class SetupParams {

  private SetupParams() {
  }

  /** Defaults: automaticReconnection true, getReceiptsAsURLs false. */
  public static Settings settings(JSONObject params) {
    Settings settings = new Settings();
    settings.automaticReconnection = booleanOr(params, "automaticReconnection", true);
    settings.getReceiptsAsURLs = booleanOr(params, "getReceiptsAsURLs", false);
    return settings;
  }

  /** The cloud API key counts only if supportsMoto is true. */
  public static HandpointCredentials credentials(JSONObject params) {
    String sharedSecret = stringOrNull(params, "sharedSecret");
    if (booleanOr(params, "supportsMoto", false)) {
      return new HandpointCredentials(sharedSecret, stringOrNull(params, "cloudApiKey"));
    }
    return new HandpointCredentials(sharedSecret);
  }

  public static boolean enrichTransactionResult(JSONObject params) {
    return booleanOr(params, "enrichTransactionResult", false);
  }

  private static boolean booleanOr(JSONObject params, String key, boolean fallback) {
    try {
      return params.getBoolean(key);
    } catch (JSONException e) {
      return fallback;
    }
  }

  private static String stringOrNull(JSONObject params, String key) {
    try {
      return params.getString(key);
    } catch (JSONException e) {
      return null;
    }
  }
}
