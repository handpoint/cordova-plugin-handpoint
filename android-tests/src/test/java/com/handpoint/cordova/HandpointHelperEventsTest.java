package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import android.content.Context;
import com.handpoint.api.shared.AuthenticationResponse;
import com.handpoint.api.shared.CardBrands;
import com.handpoint.api.shared.ConnectionMethod;
import com.handpoint.api.shared.ConnectionStatus;
import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.CustomData;
import com.handpoint.api.shared.CustomDataCallback;
import com.handpoint.api.shared.Device;
import com.handpoint.api.shared.HardwareStatus;
import com.handpoint.api.shared.LogLevel;
import com.handpoint.api.shared.NetworkStatus;
import com.handpoint.api.shared.PrintError;
import com.handpoint.api.shared.SecurityPolicyUpdatePayload;
import com.handpoint.api.shared.TransactionNotStartedCode;
import com.handpoint.api.shared.TransactionNotStartedData;
import com.handpoint.api.shared.TransactionResult;
import com.handpoint.api.shared.TransactionType;
import com.handpoint.api.shared.TypeOfResult;
import com.handpoint.api.shared.i18n.SupportedLocales;
import java.math.BigInteger;
import java.util.Arrays;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;

/**
 * Checks that each SDK callback of HandpointHelper reaches the JavaScript side as the event of the contract.
 * EventFactoryTest checks the data of each event. These tests check the wiring of each callback.
 */
public class HandpointHelperEventsTest {

  private RecordingCallbackContext reply;
  private HandpointHelper helper;

  @Before
  public void setUp() {
    reply = new RecordingCallbackContext();
    helper = new HandpointHelper(mock(Context.class));
    helper.callbackContext = reply;
  }

  private JSONObject sentEvent() throws JSONException {
    return new JSONObject(reply.only().getMessage());
  }

  private void assertEventName(String name) throws JSONException {
    assertEquals(name, sentEvent().getString("event"));
  }

  @Test
  public void everySdkCallback_sendsTheEventWithTheNameOfTheContract() throws Exception {
    Device device = new Device();
    TransactionResult result = new TransactionResult();
    String[] names = {
        "deviceDiscoveryFinished", "networkStatusChanged", "deviceLogsReady", "onMessageLogged", "receiptsReady",
        "receiptsUploaded", "transactionResultReady", "transactionStarted", "transactionNotStarted", "authStatus",
        "showMessage", "hideMessage", "hardwareStatusChanged", "printError", "printSuccess", "reportResult",
        "cardLanguage", "onKeyPressed", "supportedCardBrands", "readCard", "webViewUpdated"};
    Runnable[] callbacks = {
        () -> helper.deviceDiscoveryFinished(Arrays.asList(device)),
        () -> helper.networkStatusChanged(NetworkStatus.Online, device),
        () -> helper.deviceLogsReady("logs", device),
        () -> helper.onMessageLogged(LogLevel.Info, "message"),
        () -> helper.receiptIsReady("guid", "merchant", "customer"),
        () -> helper.receiptsUploaded("guid", "https://m", "https://c"),
        () -> helper.transactionResultReady(result, device),
        () -> helper.transactionStarted(TransactionType.SALE, new BigInteger("100"), Currency.EUR, "ref"),
        () -> helper.transactionNotStarted(new TransactionNotStartedData("ref", TransactionNotStartedCode.TERMINAL_BUSY, "busy")),
        () -> helper.authStatus(new AuthenticationResponse("ok")),
        () -> helper.showMessage("message", true, 3),
        () -> helper.hideMessage("message"),
        () -> helper.hardwareStatusChanged(HardwareStatus.ON, ConnectionMethod.BLUETOOTH),
        () -> helper.printError(PrintError.None),
        () -> helper.printSuccess(),
        () -> helper.reportResult(TypeOfResult.REPORT, "<html></html>", null, device),
        () -> helper.cardLanguage(SupportedLocales.en_US),
        () -> helper.onKeyPressed("ENTER"),
        () -> helper.supportedCardBrands(Arrays.asList(CardBrands.VISA)),
        () -> helper.readCard(CardBrands.VISA),
        () -> helper.webViewUpdate(true)};

    for (int i = 0; i < callbacks.length; i++) {
      reply.results.clear();
      callbacks[i].run();
      assertEventName(names[i]);
      assertTrue(names[i], reply.only().getKeepCallback());
    }
  }

  @Test
  public void signatureRequired_sendsTheEventWithTheMerchantReceipt() throws Exception {
    java.util.HashMap<String, String> receipt = new java.util.HashMap<>();
    receipt.put("merchantReceipt", "text");

    helper.signatureRequired(new com.handpoint.api.shared.SignatureRequest(receipt), new Device());

    assertEventName("signatureRequired");
  }

  @Test
  public void endOfTransaction_withAResult_sendsTheEvent() throws Exception {
    helper.endOfTransaction(new TransactionResult(), new Device());

    assertEventName("endOfTransaction");
  }

  @Test
  public void endOfTransaction_withoutAResult_sendsNothing() {
    helper.endOfTransaction(null, new Device());

    assertTrue(reply.results.isEmpty());
  }

  @Test
  public void dependantReversalReceived_savesTheCallbackAndSendsTheEvent() throws Exception {
    helper.dependantReversalReceived("tx-1", new EventFactoryTest.FakeResumeDependantOperation(), true);

    assertEventName("dependantReversalReceived");
    assertTrue(helper.resumeDependantOperationCallback instanceof EventFactoryTest.FakeResumeDependantOperation);
  }

  @Test
  public void controlCommands_sendTheControlCommandEventWithTheCommandAndThePayload() throws Exception {
    String[][] expected = {
        {"setKioskMode", "true"}, {"setLocale", "es_ES"}, {"setPasswordProtection", "false"},
        {"setScreenBrightness", "10,1"}};
    Runnable[] calls = {
        () -> helper.unattendedModeStatusUpdate(true), () -> helper.localeStatusUpdate("es_ES"),
        () -> helper.passwordProtectionStatusUpdate(false), () -> helper.screenBrightnessChanged(10, 1)};

    for (int i = 0; i < calls.length; i++) {
      reply.results.clear();
      calls[i].run();
      JSONObject event = sentEvent();
      assertEquals("controlCommand", event.getString("event"));
      assertEquals(expected[i][0], event.getJSONObject("data").getString("command"));
      assertEquals(expected[i][1], event.getJSONObject("data").getString("payload"));
    }
  }

  @Test
  public void securityPolicyUpdate_sendsOnlyTheSettingsThatHaveAValue() throws Exception {
    helper.securityPolicyUpdate(new SecurityPolicyUpdatePayload(true, null, false, null));

    JSONObject payload = new JSONObject(sentEvent().getJSONObject("data").getString("payload"));
    assertEquals("setSecurityPolicy", sentEvent().getJSONObject("data").getString("command"));
    assertEquals(true, payload.getBoolean("hideTabBar"));
    assertEquals(false, payload.getBoolean("brightness"));
    assertEquals(2, payload.length());
  }

  @Test
  public void enrich_savesTheCallbackAndSendsTheEvent() throws Exception {
    CustomDataCallback callback = mock(CustomDataCallback.class);

    helper.enrich(new TransactionResult(), callback);

    assertEventName("enrich");
    assertEquals(callback, helper.resumeEnrichOperationCallback);
  }

  @Test
  public void resumeEnrichOperation_withACallback_resumesWithTheLoyaltyDataAndForgetsTheCallback() throws Throwable {
    CustomDataCallback callback = mock(CustomDataCallback.class);
    helper.resumeEnrichOperationCallback = callback;

    helper.resumeEnrichOperation(reply, new JSONObject("{\"loyaltyData\":\"points:5\"}"));

    org.mockito.ArgumentCaptor<CustomData> data = org.mockito.ArgumentCaptor.forClass(CustomData.class);
    verify(callback).resume(data.capture());
    // The SDK stores custom data as base64 text.
    assertEquals("cG9pbnRzOjU=", data.getValue().value());
    assertNull(helper.resumeEnrichOperationCallback);
  }

  @Test
  public void resumeEnrichOperation_withoutACallback_repliesAnError() throws Throwable {
    helper.resumeEnrichOperation(reply, new JSONObject("{\"loyaltyData\":\"x\"}"));

    reply.assertError("Can't resume enrich operation. No enrich operation to resume");
  }

  @Test
  public void resumeEnrichOperation_withoutTheLoyaltyData_repliesAnErrorAndForgetsTheCallback() throws Throwable {
    helper.resumeEnrichOperationCallback = mock(CustomDataCallback.class);

    helper.resumeEnrichOperation(reply, new JSONObject("{}"));

    reply.assertError("Can't resume enrich operation. Incorrect parameters");
    assertNull(helper.resumeEnrichOperationCallback);
  }

  @Test
  public void screenMethods_callTheSystemWrapperAndReplyOk() throws Throwable {
    SysManagerWrapper wrapper = mock(SysManagerWrapper.class);
    helper.sysManagerWrapper = wrapper;

    helper.setBrightness(reply, new JSONObject("{\"brightness\":50}"));
    helper.turnOffScreen(reply, new JSONObject());
    helper.turnOnScreen(reply, new JSONObject());
    helper.turnOffScreenSaver(reply, new JSONObject());
    helper.turnOnScreenSaver(reply, new JSONObject());

    verify(wrapper).setBrightness(50);
    verify(wrapper).turnOffScreen();
    verify(wrapper).turnOnScreen();
    verify(wrapper).turnOffScreenSaver();
    verify(wrapper).turnOnScreenSaver();
    assertEquals(5, reply.results.size());
  }

  @Test
  public void turnOffScreen_whenTheWrapperFails_repliesTheError() throws Throwable {
    SysManagerWrapper wrapper = mock(SysManagerWrapper.class);
    org.mockito.Mockito.doThrow(new RuntimeException("no screen")).when(wrapper).turnOffScreen();
    helper.sysManagerWrapper = wrapper;

    helper.turnOffScreen(reply, new JSONObject());

    reply.assertError("Can't execute turnOffScreen. Error: no screen");
  }

  @Test
  public void setBrightness_withoutTheValue_repliesAnError() throws Throwable {
    helper.sysManagerWrapper = mock(SysManagerWrapper.class);

    helper.setBrightness(reply, new JSONObject("{}"));

    assertEquals(org.apache.cordova.PluginResult.Status.ERROR.ordinal(), reply.only().getStatus());
  }
}
