package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import android.content.Context;
import com.handpoint.api.Hapi;
import com.handpoint.api.shared.ConnectionMethod;
import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.Device;
import com.handpoint.api.shared.OperationStartResult;
import com.handpoint.api.shared.dependantoperations.ResumeDependantOperation;
import com.handpoint.api.shared.options.MerchantAuthOptions;
import com.handpoint.api.shared.options.MoToOptions;
import com.handpoint.api.shared.options.Options;
import com.handpoint.api.shared.resumeoperation.ResumeCallback;
import java.math.BigInteger;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * Checks that each method of HandpointHelper that starts an SDK transaction passes the values from the
 * JavaScript call to the SDK, and replies with the result of the SDK.
 */
public class HandpointHelperSdkCallsTest {

  private static final BigInteger AMOUNT = new BigInteger("1000");
  private static final String AMOUNT_AND_CURRENCY = "\"amount\":\"1000\",\"currency\":978";
  private static final String ORIGINAL = "\"originalTransactionID\":\"tx-1\"";

  private Hapi api;
  private RecordingCallbackContext reply;
  private HandpointHelper helper;

  @Before
  public void setUp() {
    // Each SDK call that starts a transaction answers "started" unless a test says otherwise.
    api = mock(Hapi.class, invocation -> OperationStartResult.class.equals(invocation.getMethod().getReturnType())
        ? new OperationStartResult(true, "ref-1", "", false)
        : Mockito.RETURNS_DEFAULTS.answer(invocation));
    reply = new RecordingCallbackContext();
    helper = new HandpointHelper(mock(Context.class));
    helper.api = api;
  }

  private static JSONObject params(String json) throws JSONException {
    return new JSONObject(json);
  }

  private static OperationStartResult refused() {
    return new OperationStartResult(false, "", "", false);
  }

  @Test
  public void automaticRefund_passesTheValuesToTheSdkAndRepliesWithTheReference() throws Throwable {
    helper.automaticRefund(reply, params("{" + AMOUNT_AND_CURRENCY + "," + ORIGINAL + "}"));

    verify(api).automaticRefund(eq(AMOUNT), eq(Currency.EUR), eq("tx-1"), any(MoToOptions.class));
    reply.assertSuccess("ref-1");
  }

  @Test
  public void automaticRefund_withoutOriginalTransactionId_repliesAnError() throws Throwable {
    helper.automaticRefund(reply, params("{" + AMOUNT_AND_CURRENCY + "}"));

    verifyNoInteractions(api);
    reply.assertError("Can't send refund operation to device. Incorrect parameters");
  }

  @Test
  public void automaticRefund_whenTheSdkRefuses_repliesWithTheDefaultText() throws Throwable {
    when(api.automaticRefund(any(BigInteger.class), any(Currency.class), anyString(), any(MoToOptions.class)))
        .thenReturn(refused());

    helper.automaticRefund(reply, params("{" + AMOUNT_AND_CURRENCY + "," + ORIGINAL + "}"));

    reply.assertError("Can't send refund operation to device");
  }

  @Test
  public void refundReversal_passesTheValuesToTheSdk() throws Throwable {
    helper.refundReversal(reply, params("{" + AMOUNT_AND_CURRENCY + "," + ORIGINAL + "}"));

    verify(api).refundReversal(eq(AMOUNT), eq(Currency.EUR), eq("tx-1"),
        any(com.handpoint.api.shared.options.RefundReversalOptions.class));
    reply.assertSuccess("ok");
  }

  @Test
  public void refundReversal_withoutAmount_repliesAnError() throws Throwable {
    helper.refundReversal(reply, params("{\"currency\":978," + ORIGINAL + "}"));

    verifyNoInteractions(api);
    reply.assertError("Can't send refundReversal operation to device. Incorrect parameters");
  }

  @Test
  public void tokenizeCard_startsTheTokenizationAndReplies() throws Throwable {
    helper.tokenizeCard(reply, params("{}"));

    verify(api).tokenizeCard(any(Options.class));
    reply.assertSuccess("ok");
  }

  @Test
  public void tokenizeCard_whenTheSdkRefuses_repliesWithTheDefaultText() throws Throwable {
    when(api.tokenizeCard(any(Options.class))).thenReturn(refused());

    helper.tokenizeCard(reply, params("{}"));

    reply.assertError("Can't send tokenizeCard operation to device");
  }

  @Test
  public void motoRefund_passesTheValuesToTheSdk() throws Throwable {
    helper.motoRefund(reply, params("{" + AMOUNT_AND_CURRENCY + "," + ORIGINAL + "}"));

    verify(api).motoRefund(eq(AMOUNT), eq(Currency.EUR), eq("tx-1"), any(MoToOptions.class));
    reply.assertSuccess("ok");
  }

  @Test
  public void motoRefund_withoutOriginalTransactionId_repliesAnError() throws Throwable {
    helper.motoRefund(reply, params("{" + AMOUNT_AND_CURRENCY + "}"));

    reply.assertError("Can't send motoRefund operation to the api. Incorrect parameters");
  }

  @Test
  public void motoReversal_passesTheOriginalTransactionIdToTheSdk() throws Throwable {
    helper.motoReversal(reply, params("{" + ORIGINAL + "}"));

    verify(api).motoReversal("tx-1");
    reply.assertSuccess("ok");
  }

  @Test
  public void motoReversal_whenTheSdkRefuses_repliesWithTheDefaultText() throws Throwable {
    when(api.motoReversal(anyString())).thenReturn(refused());

    helper.motoReversal(reply, params("{" + ORIGINAL + "}"));

    reply.assertError("Can't send motoReversal operation to the api");
  }

  @Test
  public void motoPreauthorization_passesTheValuesToTheSdk() throws Throwable {
    helper.motoPreauthorization(reply, params("{" + AMOUNT_AND_CURRENCY + "}"));

    verify(api).motoPreauthorization(eq(AMOUNT), eq(Currency.EUR), any(MoToOptions.class));
    reply.assertSuccess("ok");
  }

  @Test
  public void preAuthorization_passesTheValuesToTheSdkAndRepliesWithTheReference() throws Throwable {
    helper.preAuthorization(reply, params("{" + AMOUNT_AND_CURRENCY + "}"));

    verify(api).preAuthorization(eq(AMOUNT), eq(Currency.EUR), any(MerchantAuthOptions.class));
    reply.assertSuccess("ref-1");
  }

  @Test
  public void preAuthorization_withoutCurrency_repliesAnError() throws Throwable {
    helper.preAuthorization(reply, params("{\"amount\":\"1000\"}"));

    reply.assertError("Can't send preAuthorization operation to the api. Incorrect parameters");
  }

  @Test
  public void preAuthorizationReversal_passesTheOriginalTransactionIdToTheSdk() throws Throwable {
    helper.preAuthorizationReversal(reply, params("{" + ORIGINAL + "}"));

    verify(api).preAuthorizationReversal(eq("tx-1"), any(Options.class));
    reply.assertSuccess("ok");
  }

  @Test
  public void preAuthorizationIncrease_passesTheValuesToTheSdk() throws Throwable {
    helper.preAuthorizationIncrease(reply, params("{" + AMOUNT_AND_CURRENCY + "," + ORIGINAL + "}"));

    verify(api).preAuthorizationIncrease(eq(AMOUNT), eq(Currency.EUR), eq("tx-1"), any(Options.class));
    reply.assertSuccess("ok");
  }

  @Test
  public void preAuthorizationCapture_passesTheValuesToTheSdk() throws Throwable {
    helper.preAuthorizationCapture(reply, params("{" + AMOUNT_AND_CURRENCY + "," + ORIGINAL + "}"));

    verify(api).preAuthorizationCapture(eq(AMOUNT), eq(Currency.EUR), eq("tx-1"), any(Options.class));
    reply.assertSuccess("ok");
  }

  @Test
  public void preAuthorizationCapture_whenTheSdkRefuses_repliesWithTheDefaultText() throws Throwable {
    when(api.preAuthorizationCapture(any(BigInteger.class), any(Currency.class), anyString(), any(Options.class)))
        .thenReturn(refused());

    helper.preAuthorizationCapture(reply, params("{" + AMOUNT_AND_CURRENCY + "," + ORIGINAL + "}"));

    reply.assertError("Can't send preAuthorizationCapture operation to the api");
  }

  @Test
  public void finishTokenizedWithoutCardOperation_withACallback_finishesAndReplies() throws Throwable {
    ResumeCallback resume = mock(ResumeCallback.class);
    helper.resumeTokenizedOperationCallback = resume;

    helper.finishTokenizedWithoutCardOperation(reply, new JSONObject());

    verify(resume).finishWithoutCardOperation();
    reply.assertSuccess("ok");
  }

  @Test
  public void finishTokenizedWithoutCardOperation_withoutACallback_repliesAnError() throws Throwable {
    helper.finishTokenizedWithoutCardOperation(reply, new JSONObject());

    reply.assertError("Can't finish tokenized operation. No operation to cancel");
  }

  @Test
  public void finishDependantOperationWithoutCardOperation_withACallback_finishesAndForgetsIt() throws Throwable {
    ResumeDependantOperation resume = mock(ResumeDependantOperation.class);
    helper.resumeDependantOperationCallback = resume;

    helper.finishDependantOperationWithoutCardOperation(reply, new JSONObject());

    verify(resume).finishWithoutCardOperation();
    reply.assertSuccess("ok");
    assertEquals(null, helper.resumeDependantOperationCallback);
  }

  @Test
  public void finishDependantOperationWithoutCardOperation_withoutACallback_repliesAnError() throws Throwable {
    helper.finishDependantOperationWithoutCardOperation(reply, new JSONObject());

    reply.assertError("Can't finish without card. No operation to finish");
  }

  @Test
  public void cancelDependantOperation_withACallback_cancelsAndForgetsIt() throws Throwable {
    ResumeDependantOperation resume = mock(ResumeDependantOperation.class);
    helper.resumeDependantOperationCallback = resume;

    helper.cancelDependantOperation(reply, new JSONObject());

    verify(resume).cancel();
    reply.assertSuccess("ok");
    assertEquals(null, helper.resumeDependantOperationCallback);
  }

  @Test
  public void cancelDependantOperation_withoutACallback_repliesAnError() throws Throwable {
    helper.cancelDependantOperation(reply, new JSONObject());

    reply.assertError("Can't cancel dependant operation. No operation to cancel");
  }

  @Test
  public void stopCurrentTransaction_whenTheSdkStops_repliesOk() throws Throwable {
    when(api.stopCurrentTransaction()).thenReturn(true);

    helper.stopCurrentTransaction(reply, new JSONObject());

    reply.assertSuccess("ok");
  }

  @Test
  public void stopCurrentTransaction_whenTheSdkDoesNotStop_repliesAnError() throws Throwable {
    helper.stopCurrentTransaction(reply, new JSONObject());

    reply.assertError("Can't sop current transaction");
  }

  @Test
  public void cancelRequest_alwaysRepliesAnError() throws Throwable {
    helper.cancelRequest(reply, new JSONObject());

    reply.assertError("Can't send cancelRequest operation to device");
  }

  @Test
  public void signatureResult_passesTheDecisionToTheSdk() throws Throwable {
    when(api.signatureResult(true)).thenReturn(true);

    helper.signatureResult(reply, params("{\"accepted\":true}"));

    reply.assertSuccess("ok");
  }

  @Test
  public void signatureResult_whenTheSdkRefuses_repliesAnError() throws Throwable {
    helper.signatureResult(reply, params("{\"accepted\":false}"));

    reply.assertError("Can't send signatureResult operation to device");
  }

  @Test
  public void signatureResult_withoutTheDecision_repliesAnError() throws Throwable {
    helper.signatureResult(reply, params("{}"));

    reply.assertError("Can't send signatureResult operation to device. Incorrect parameters");
  }

  @Test
  public void connect_passesTheDeviceToTheSdkAndKeepsIt() throws Throwable {
    when(api.connect(any(Device.class))).thenReturn(true);

    helper.connect(reply, params("{\"device\":{\"name\":\"PAX\",\"address\":\"1.2.3.4\",\"port\":\"1234\","
        + "\"connectionMethod\":0,\"forceReconnect\":true}}"));

    ArgumentCaptor<Device> device = ArgumentCaptor.forClass(Device.class);
    verify(api).connect(device.capture());
    assertEquals("PAX", device.getValue().getName());
    assertEquals("1.2.3.4", device.getValue().getAddress());
    assertTrue(device.getValue().getForceReconnect());
    assertEquals(device.getValue(), helper.device);
    reply.assertSuccess("ok");
  }

  @Test
  public void connect_withoutForceReconnect_doesNotForceTheReconnection() throws Throwable {
    when(api.connect(any(Device.class))).thenReturn(true);

    helper.connect(reply, params("{\"device\":{\"name\":\"PAX\",\"address\":\"1.2.3.4\",\"port\":\"1234\","
        + "\"connectionMethod\":0}}"));

    assertEquals(false, helper.device.getForceReconnect());
  }

  @Test
  public void connect_whenTheSdkCannotConnect_repliesAnError() throws Throwable {
    helper.connect(reply, params("{\"device\":{\"name\":\"PAX\",\"address\":\"a\",\"port\":\"1\","
        + "\"connectionMethod\":0}}"));

    reply.assertError("Can't connect to device");
  }

  @Test
  public void connect_withoutTheDevice_repliesAnError() throws Throwable {
    helper.connect(reply, params("{}"));

    reply.assertError("Can't connect to device. Incorrect parameters");
  }

  @Test
  public void disconnect_repliesWithTheResultOfTheSdk() throws Throwable {
    when(api.disconnect()).thenReturn(true);
    helper.disconnect(reply, new JSONObject());
    reply.assertSuccess("ok");

    RecordingCallbackContext second = new RecordingCallbackContext();
    when(api.disconnect()).thenReturn(false);
    helper.disconnect(second, new JSONObject());
    second.assertError("Can't disconnect from device");
  }

  @Test
  public void setLogLevel_withoutTheLevel_repliesAnError() throws Throwable {
    helper.setLogLevel(reply, params("{}"));

    reply.assertError("Can't send setLogLevel operation to device. Incorrect parameters");
  }

  @Test
  public void setLogLevel_whenTheSdkAccepts_repliesOk() throws Throwable {
    when(api.setLogLevel(any())).thenReturn(true);

    helper.setLogLevel(reply, params("{\"level\":3}"));

    reply.assertSuccess("ok");
  }

  @Test
  public void setLogLevel_whenTheSdkRefuses_repliesAnError() throws Throwable {
    helper.setLogLevel(reply, params("{\"level\":3}"));

    reply.assertError("Can't send setLogLevel operation to device");
  }

  @Test
  public void update_repliesWithTheResultOfTheSdk() throws Throwable {
    when(api.update()).thenReturn(true);
    helper.update(reply, new JSONObject());
    reply.assertSuccess("ok");

    RecordingCallbackContext second = new RecordingCallbackContext();
    when(api.update()).thenReturn(false);
    helper.update(second, new JSONObject());
    second.assertError("Can't send update operation to device");
  }

  @Test
  public void listDevices_startsTheSearchForTheConnectionMethod() throws Throwable {
    helper.listDevices(reply, params("{\"connectionMethod\":1}"));

    verify(api).searchDevices(ConnectionMethod.values()[1]);
    reply.assertSuccess("ok");
  }

  @Test
  public void listDevices_withoutTheConnectionMethod_repliesAnError() throws Throwable {
    helper.listDevices(reply, params("{}"));

    reply.assertError("Can't execute listDevices. Incorrect parameters");
  }

  @Test
  public void printReceipt_passesTheReceiptToTheSdk() throws Throwable {
    helper.printReceipt(reply, params("{\"receipt\":\"<html></html>\"}"));

    verify(api).printReceipt("<html></html>");
    reply.assertSuccess("ok");
  }

  @Test
  public void printReceipt_withoutTheReceipt_repliesAnError() throws Throwable {
    helper.printReceipt(reply, params("{}"));

    reply.assertError("Can't execute printReceipt. Incorrect parameters");
  }

  @Test
  public void getTransactionStatus_passesTheReferenceToTheSdk() throws Throwable {
    helper.getTransactionStatus(reply, params("{\"transactionReference\":\"ref-9\"}"));

    verify(api).getTransactionStatus("ref-9");
    reply.assertSuccess("ok");
  }

  @Test
  public void getTransactionStatus_withoutTheReference_repliesAnError() throws Throwable {
    helper.getTransactionStatus(reply, params("{}"));

    reply.assertError("Can't execute getTransactionStatus. Incorrect parameters");
  }

  @Test
  public void setLocale_passesTheLocaleToTheSdk() throws Throwable {
    helper.setLocale(reply, params("{\"locale\":\"en_US\"}"));

    verify(api).setLocale(com.handpoint.api.shared.i18n.SupportedLocales.en_US);
    reply.assertSuccess("ok");
  }

  @Test
  public void setLocale_withoutTheLocale_repliesAnError() throws Throwable {
    helper.setLocale(reply, params("{}"));

    reply.assertError("Can not execute setLocale. Incorrect parameters");
  }

  @Test
  public void getTransactionsReport_passesTheReportConfigurationToTheSdk() throws Throwable {
    helper.getTransactionsReport(reply, params("{\"currency\":978}"));

    verify(api).getTransactionsReport(any(com.handpoint.api.shared.ReportConfiguration.class));
    reply.assertSuccess("ok");
  }

  @Test
  public void eventHandler_savesTheCallbackContextAndKeepsItOpen() throws Throwable {
    helper.eventHandler(reply, new JSONObject());

    assertEquals(reply, helper.callbackContext);
    assertTrue(reply.only().getKeepCallback());
  }

  @Test
  public void staticReplies_doNotCallTheSdk() throws Throwable {
    helper.setSharedSecret(reply, new JSONObject());
    helper.applicationDidGoBackground(reply, new JSONObject());
    helper.tipAdjustment(reply, new JSONObject());
    helper.getPendingTransaction(reply, new JSONObject());

    assertEquals(3, reply.results.size());
    assertEquals("\"Can't send getPendingTransaction operation to device\"", reply.results.get(2).getMessage());
    verifyNoInteractions(api);
  }

  @Test
  public void printDetailedLog_withTheLog_repliesOk() throws Throwable {
    helper.printDetailedLog(reply, params("{\"log\":\"text\"}"));

    reply.assertSuccess("ok");
  }

  @Test
  public void printDetailedLog_withoutTheLog_repliesTwoErrors() throws Throwable {
    helper.printDetailedLog(reply, params("{}"));

    assertEquals(2, reply.results.size());
  }
}
