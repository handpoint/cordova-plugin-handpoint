package com.handpoint.cordova.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.handpoint.api.HandpointCredentials;
import com.handpoint.api.Settings;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class SetupParamsTest {

  @Test
  public void settings_emptyParams_reconnectsAutomaticallyAndSendsNoReceiptUrls() {
    Settings settings = SetupParams.settings(new JSONObject());

    assertTrue(settings.automaticReconnection);
    assertFalse(settings.getReceiptsAsURLs);
  }

  @Test
  public void settings_valuesGiven_keepsThem() throws JSONException {
    JSONObject params = new JSONObject().put("automaticReconnection", false).put("getReceiptsAsURLs", true);

    Settings settings = SetupParams.settings(params);

    assertFalse(settings.automaticReconnection);
    assertTrue(settings.getReceiptsAsURLs);
  }

  @Test
  public void credentials_withoutMoto_ignoresTheCloudApiKey() throws JSONException {
    JSONObject params = new JSONObject().put("sharedSecret", "SECRET1").put("cloudApiKey", "key");

    HandpointCredentials credentials = SetupParams.credentials(params);

    assertEquals("SECRET1", credentials.getSharedSecret());
    assertNull(credentials.getCloudApiKey());
  }

  @Test
  public void credentials_withMoto_keepsTheCloudApiKey() throws JSONException {
    JSONObject params = new JSONObject()
        .put("sharedSecret", "SECRET1").put("supportsMoto", true).put("cloudApiKey", "key");

    HandpointCredentials credentials = SetupParams.credentials(params);

    assertEquals("SECRET1", credentials.getSharedSecret());
    assertEquals("key", credentials.getCloudApiKey());
  }

  @Test
  public void credentials_withMotoAndNoCloudApiKey_hasNoCloudApiKey() throws JSONException {
    JSONObject params = new JSONObject().put("sharedSecret", "SECRET1").put("supportsMoto", true);

    assertNull(SetupParams.credentials(params).getCloudApiKey());
  }

  @Test
  public void enrichTransactionResult_missingKey_returnsFalse() {
    assertFalse(SetupParams.enrichTransactionResult(new JSONObject()));
  }

  @Test
  public void enrichTransactionResult_true_returnsTrue() throws JSONException {
    assertTrue(SetupParams.enrichTransactionResult(new JSONObject().put("enrichTransactionResult", true)));
  }
}
