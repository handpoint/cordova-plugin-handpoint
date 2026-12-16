package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;

import android.content.Context;
import com.handpoint.api.Hapi;
import com.handpoint.api.HapiFactory;
import com.handpoint.api.HandpointCredentials;
import com.handpoint.api.Settings;
import com.handpoint.api.shared.Device;
import com.handpoint.api.shared.StatusInfo;
import java.util.Collections;
import org.apache.cordova.PluginResult;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

/**
 * Tests the methods of HandpointHelper that start the SDK (setup), read the SDK (version, device information)
 * or call the private part of the SDK with reflection. The PAX hardware library is not on a JVM, so a call to the
 * private part fails here. The tests check that the helper reports the failure to the JavaScript side.
 */
public class HandpointHelperSystemTest {

  private RecordingCallbackContext reply;
  private HandpointHelper helper;

  @Before
  public void setUp() {
    reply = new RecordingCallbackContext();
    helper = new HandpointHelper(mock(Context.class));
  }

  private static JSONObject setupParams(boolean enrich) throws JSONException {
    return new JSONObject().put("sharedSecret", "SECRET1").put("cloudApiKey", "key").put("enrichTransactionResult", enrich);
  }

  @Test
  public void setup_withoutEnrich_createsTheSdkInterfaceAndRegistersTheHelperForEvents() throws Throwable {
    Hapi api = mock(Hapi.class);
    try (MockedStatic<HapiFactory> factory = mockStatic(HapiFactory.class)) {
      factory.when(() -> HapiFactory.getAsyncInterface(any(com.handpoint.api.shared.Events.PosRequired.class),
          any(Context.class), any(HandpointCredentials.class), any(Settings.class))).thenReturn(api);

      helper.setup(reply, setupParams(false));

      assertEquals(api, helper.api);
      verify(api).registerEventsDelegate(helper);
      reply.assertSuccess("ok");
    }
  }

  @Test
  public void setup_withEnrich_passesTheHelperAsTheEnricher() throws Throwable {
    Hapi api = mock(Hapi.class);
    try (MockedStatic<HapiFactory> factory = mockStatic(HapiFactory.class)) {
      factory.when(() -> HapiFactory.getAsyncInterface(any(com.handpoint.api.shared.Events.PosRequired.class),
          any(Context.class), any(HandpointCredentials.class), any(Settings.class),
          any(com.handpoint.api.shared.Events.TransactionResultEnricher.class))).thenReturn(api);

      helper.setup(reply, setupParams(true));

      assertEquals(api, helper.api);
      reply.assertSuccess("ok");
    }
  }

  @Test
  public void getSDKVersion_repliesWithTheVersionOfTheSdk() throws Throwable {
    helper.getSDKVersion(reply, new JSONObject());

    assertEquals(PluginResult.Status.OK.ordinal(), reply.only().getStatus());
    assertTrue(reply.only().getMessage().length() > 2);
  }

  @Test
  public void getDeviceInfo_repliesWithTheDeviceInformationAsJson() throws Throwable {
    helper.getDeviceInfo(reply, new JSONObject());

    String message = reply.only().getMessage();
    assertEquals(PluginResult.Status.OK.ordinal(), reply.only().getStatus());
    assertTrue(message, message.contains("sdkVersion"));
  }

  @Test
  public void getDeviceInfo_whenTheWrapperFails_repliesTheError() throws Throwable {
    SysManagerWrapper wrapper = mock(SysManagerWrapper.class);
    org.mockito.Mockito.when(wrapper.getDeviceInfo()).thenThrow(new RuntimeException("boom"));
    helper.sysManagerWrapper = wrapper;

    helper.getDeviceInfo(reply, new JSONObject());

    reply.assertError("Can't execute getDeviceInfo. Error: boom");
  }

  @Test
  public void currentTransactionStatus_sendsTheEvent() throws Exception {
    helper.callbackContext = reply;
    StatusInfo info = new StatusInfo(true, StatusInfo.Status.values()[0],
        com.handpoint.api.shared.i18n.SupportedLocales.en_US, "message",
        new com.handpoint.api.shared.DeviceStatus("a", "b", "c", "d", "e", "f", "g", "h", "i"),
        Collections.emptyMap());

    helper.currentTransactionStatus(info, new Device());

    assertEquals("currentTransactionStatus", new JSONObject(reply.only().getMessage()).getString("event"));
  }

  @Test
  public void methodsThatCallThePrivateSdk_whenTheCallFails_replyAnErrorThatNamesTheMethod() throws Throwable {
    String[] names = {"reboot", "blockUiBars", "unblockUiBars", "disableNavigationBar", "enableNavigationBar"};
    String[] prefixes = {"reboot Error -> Method not implemented", "blockUiBars Error -> Method not implemented",
        "unblockUiBars Error -> Method not implemented", "setNavigationBarStatus Error -> Method not implemented",
        "setNavigationBarStatus Error -> Method not implemented"};

    for (int i = 0; i < names.length; i++) {
      RecordingCallbackContext context = new RecordingCallbackContext();
      HandpointHelper.class.getMethod(names[i], org.apache.cordova.CallbackContext.class, JSONObject.class)
          .invoke(helper, context, new JSONObject());

      PluginResult first = context.results.get(0);
      assertEquals(names[i], PluginResult.Status.ERROR.ordinal(), first.getStatus());
      assertTrue(names[i] + ": " + first.getMessage(), first.getMessage().startsWith("\"" + prefixes[i]));
    }
  }

  @Test
  public void setApn_withoutTheParameters_repliesAnError() throws Throwable {
    helper.setApn(reply, new JSONObject());

    PluginResult first = reply.results.get(0);
    assertEquals(PluginResult.Status.ERROR.ordinal(), first.getStatus());
    assertTrue(first.getMessage().startsWith("\"setApn Error -> Method not implemented"));
  }

  @Test
  public void mposAuth_whenTheAuthenticationFails_repliesAnError() throws Throwable {
    helper.mposAuth(reply, new JSONObject());

    assertEquals(PluginResult.Status.ERROR.ordinal(), reply.results.get(0).getStatus());
    assertTrue(reply.results.get(0).getMessage().startsWith("\"Auth Error -> Method not implemented"));
  }

  @Test
  public void updateWebView_whenTheUpdateFails_repliesAnError() throws Throwable {
    helper.updateWebView(reply, new JSONObject());

    assertEquals(PluginResult.Status.ERROR.ordinal(), reply.results.get(0).getStatus());
    assertTrue(reply.results.get(0).getMessage().startsWith("\"UpdateWebView Error -> Method not implemented"));
  }

  @Test
  public void queriesAndKeyMethods_replyWithoutAnError() throws Throwable {
    String[] names = {"enableVolumeKeys", "disableVolumeKeys", "hasWifiModule", "hasPrinterModule",
        "hasPhysicalKeyboardModule", "getPaxSerialNumber", "getPaxModel"};

    for (String name : names) {
      RecordingCallbackContext context = new RecordingCallbackContext();
      HandpointHelper.class.getMethod(name, org.apache.cordova.CallbackContext.class, JSONObject.class)
          .invoke(helper, context, new JSONObject());

      assertEquals(name, 1, context.results.size());
      assertEquals(name, PluginResult.Status.OK.ordinal(), context.results.get(0).getStatus());
    }
  }
}
