package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import android.content.Context;
import com.handpoint.api.Hapi;
import com.handpoint.api.shared.CardTokenizationData;
import com.handpoint.api.shared.ConnectionStatus;
import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.Device;
import com.handpoint.api.shared.OperationStartResult;
import com.handpoint.api.shared.dependantoperations.DependantOperationDTO;
import com.handpoint.api.shared.dependantoperations.ResumeDependantOperation;
import com.handpoint.api.shared.operations.OperationDto;
import com.handpoint.api.shared.options.MoToOptions;
import com.handpoint.api.shared.options.RefundOptions;
import com.handpoint.api.shared.options.SaleOptions;
import com.handpoint.api.shared.options.SaleReversalOptions;
import com.handpoint.api.shared.resumeoperation.ResumeCallback;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.PluginResult;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

/**
 * Runs HandpointHelper on a JVM. The SDK interface Hapi is a fake, and the replies go to a recording callback
 * context. The tests check what the helper sends to the SDK and what it replies to the JavaScript side.
 */
public class HandpointHelperTest {

  private static final BigInteger AMOUNT = new BigInteger("1000");
  private static final String TIP_OPTIONS =
      "{\"checkDuplicates\":true,\"tipConfiguration\":{\"headerName\":\"Tip Menu\",\"tipPercentages\":[18,20,23],"
          + "\"enterAmountEnabled\":false,\"skipEnabled\":true}}";

  /** Keeps each reply of the helper. */
  private static final class RecordingCallbackContext extends CallbackContext {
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
  }

  /** Records the call. The fields are transient, so Gson does not write them when the helper builds the event. */
  private static final class RecordingResume implements ResumeCallback {
    transient OperationDto resumed;
    transient boolean cancelled;

    @Override
    public void resume(OperationDto operation) {
      resumed = operation;
    }

    @Override
    public void finishWithoutCardOperation() {
    }

    @Override
    public void cancel() {
      cancelled = true;
    }
  }

  private static final class RecordingDependantResume implements ResumeDependantOperation {
    transient DependantOperationDTO executed;

    @Override
    public void executeDependantOperation(DependantOperationDTO operation) {
      executed = operation;
    }

    @Override
    public void finishWithoutCardOperation() {
    }

    @Override
    public void cancel() {
    }
  }

  private Hapi api;
  private RecordingCallbackContext reply;
  private HandpointHelper helper;

  @Before
  public void setUp() {
    api = mock(Hapi.class);
    reply = new RecordingCallbackContext();
    helper = new HandpointHelper(mock(Context.class));
    helper.api = api;
  }

  private static OperationStartResult started(String reference) {
    return new OperationStartResult(true, reference, "", false);
  }

  private static OperationStartResult refused(String errorMessage) {
    return new OperationStartResult(false, "", errorMessage, false);
  }

  private static JSONObject params(String json) throws JSONException {
    return new JSONObject(json);
  }

  private void assertSuccess(String message) {
    PluginResult result = reply.only();
    assertEquals(PluginResult.Status.OK.ordinal(), result.getStatus());
    assertEquals("\"" + message + "\"", result.getMessage());
  }

  private void assertError(String message) {
    PluginResult result = reply.only();
    assertEquals(PluginResult.Status.ERROR.ordinal(), result.getStatus());
    assertEquals("\"" + message + "\"", result.getMessage());
  }

  @Test
  public void sale_withTipOptions_passesTheAmountTheCurrencyAndTheOptionsToTheSdk() throws Throwable {
    when(api.sale(any(BigInteger.class), any(Currency.class), any(SaleOptions.class))).thenReturn(started("ref-1"));

    helper.sale(reply, params("{\"amount\":\"1000\",\"currency\":978,\"options\":" + TIP_OPTIONS + "}"));

    ArgumentCaptor<SaleOptions> options = ArgumentCaptor.forClass(SaleOptions.class);
    verify(api).sale(eq(AMOUNT), eq(Currency.EUR), options.capture());
    assertFalse(options.getValue().getTipConfiguration().isEnterAmountEnabled());
    assertTrue(options.getValue().getTipConfiguration().isSkipEnabled());
    assertSuccess("ref-1");
  }

  @Test
  public void sale_withoutOptions_passesTheSdkDefaultOptions() throws Throwable {
    when(api.sale(any(BigInteger.class), any(Currency.class), any(SaleOptions.class))).thenReturn(started("ref-2"));

    helper.sale(reply, params("{\"amount\":\"1000\",\"currency\":978}"));

    ArgumentCaptor<SaleOptions> options = ArgumentCaptor.forClass(SaleOptions.class);
    verify(api).sale(eq(AMOUNT), eq(Currency.EUR), options.capture());
    assertTrue(options.getValue().getCheckDuplicates());
    assertNull(options.getValue().getTipConfiguration());
  }

  @Test
  public void sale_withOptionsThatCannotBeRead_repliesAnErrorAndDoesNotCallTheSdk() throws Throwable {
    helper.sale(reply, params("{\"amount\":\"1000\",\"currency\":978,\"options\":{\"checkDuplicates\":1}}"));

    verifyNoInteractions(api);
    assertError("Can't send sale operation to device. Incorrect parameters");
  }

  @Test
  public void sale_withoutAmount_repliesAnErrorAndDoesNotCallTheSdk() throws Throwable {
    helper.sale(reply, params("{\"currency\":978}"));

    verifyNoInteractions(api);
    assertError("Can't send sale operation to device. Incorrect parameters");
  }

  @Test
  public void sale_whenTheSdkRefusesWithAMessage_repliesWithTheSdkMessage() throws Throwable {
    when(api.sale(any(BigInteger.class), any(Currency.class), any(SaleOptions.class)))
        .thenReturn(refused("Terminal is busy"));

    helper.sale(reply, params("{\"amount\":\"1000\",\"currency\":978}"));

    assertError("Terminal is busy");
  }

  @Test
  public void sale_whenTheSdkRefusesWithoutAMessage_repliesWithTheDefaultText() throws Throwable {
    when(api.sale(any(BigInteger.class), any(Currency.class), any(SaleOptions.class))).thenReturn(refused("  "));

    helper.sale(reply, params("{\"amount\":\"1000\",\"currency\":978}"));

    assertError("Can't send sale operation to device");
  }

  @Test
  public void sale_withTokenize_startsATokenizedOperationAndNotASale() throws Throwable {
    when(api.tokenizedOperation(any(BigInteger.class), any(Currency.class), any(SaleOptions.class)))
        .thenReturn(started("ref-3"));

    helper.sale(reply, params("{\"amount\":\"1000\",\"currency\":978,\"tokenize\":\"true\"}"));

    verify(api).tokenizedOperation(eq(AMOUNT), eq(Currency.EUR), any(SaleOptions.class));
    verify(api, never()).sale(any(BigInteger.class), any(Currency.class), any(SaleOptions.class));
    assertSuccess("ref-3");
  }

  @Test
  public void refund_withOriginalTransactionId_passesItToTheSdk() throws Throwable {
    when(api.refund(any(BigInteger.class), any(Currency.class), any(String.class), any(RefundOptions.class)))
        .thenReturn(started("ref-4"));

    helper.refund(reply, params("{\"amount\":\"1000\",\"currency\":978,\"originalTransactionID\":\"tx-1\"}"));

    verify(api).refund(eq(AMOUNT), eq(Currency.EUR), eq("tx-1"), any(RefundOptions.class));
    assertSuccess("ref-4");
  }

  @Test
  public void refund_withEmptyOriginalTransactionId_startsARefundWithoutIt() throws Throwable {
    when(api.refund(any(BigInteger.class), any(Currency.class), any(RefundOptions.class)))
        .thenReturn(started("ref-5"));

    helper.refund(reply, params("{\"amount\":\"1000\",\"currency\":978,\"originalTransactionID\":\"\"}"));

    verify(api).refund(eq(AMOUNT), eq(Currency.EUR), any(RefundOptions.class));
    assertSuccess("ref-5");
  }

  @Test
  public void refund_withoutOriginalTransactionIdKey_repliesAnError() throws Throwable {
    helper.refund(reply, params("{\"amount\":\"1000\",\"currency\":978}"));

    verifyNoInteractions(api);
    assertError("Can't send refund operation to device. Incorrect parameters");
  }

  @Test
  public void saleReversal_withCardPresent_passesTheReversalOptionsToTheSdk() throws Throwable {
    when(api.saleReversal(any(BigInteger.class), any(Currency.class), any(String.class),
        any(SaleReversalOptions.class))).thenReturn(started("ref-6"));

    helper.saleReversal(reply,
        params("{\"amount\":\"1000\",\"currency\":978,\"originalTransactionID\":\"tx-2\",\"cardPresent\":\"true\"}"));

    verify(api).saleReversal(eq(AMOUNT), eq(Currency.EUR), eq("tx-2"), any(SaleReversalOptions.class));
    assertSuccess("ok");
  }

  @Test
  public void motoSale_withMotoOptions_passesThemToTheSdk() throws Throwable {
    when(api.motoSale(any(BigInteger.class), any(Currency.class), any(MoToOptions.class)))
        .thenReturn(started("ref-7"));

    helper.motoSale(reply, params(
        "{\"amount\":\"1000\",\"currency\":978,\"options\":{\"channel\":\"TO\",\"customerReference\":\"ref-1\"}}"));

    ArgumentCaptor<MoToOptions> options = ArgumentCaptor.forClass(MoToOptions.class);
    verify(api).motoSale(eq(AMOUNT), eq(Currency.EUR), options.capture());
    assertEquals("ref-1", options.getValue().getCustomerReference());
    assertSuccess("ok");
  }

  @Test
  public void resumeTokenizedOperation_afterATokenizedSale_resumesWithASaleThatHasTheOptions() throws Throwable {
    when(api.tokenizedOperation(any(BigInteger.class), any(Currency.class), any(SaleOptions.class)))
        .thenReturn(started("ref-8"));
    RecordingResume resume = new RecordingResume();
    helper.sale(new RecordingCallbackContext(),
        params("{\"amount\":\"1000\",\"currency\":978,\"tokenize\":\"true\"}"));
    helper.cardTokenized(resume, new CardTokenizationData());

    helper.resumeTokenizedOperation(reply,
        params("{\"amount\":\"1500\",\"currency\":978,\"options\":" + TIP_OPTIONS + "}"));

    OperationDto.Sale sale = (OperationDto.Sale) resume.resumed;
    assertEquals(new BigInteger("1500"), sale.getAmount());
    assertTrue(sale.getOptions().getTipConfiguration().isSkipEnabled());
    assertSuccess("ok");
  }

  @Test
  public void resumeTokenizedOperation_withoutACardTokenizedEvent_repliesAnError() throws Throwable {
    helper.resumeTokenizedOperation(reply, params("{\"amount\":\"1000\",\"currency\":978}"));

    assertError("Can't resume tokenized operation. No operation to resume");
  }

  @Test
  public void resumeTokenizedOperation_calledTwice_repliesAnErrorTheSecondTime() throws Throwable {
    helper.cardTokenized(new RecordingResume(), new CardTokenizationData());
    helper.resumeTokenizedOperation(new RecordingCallbackContext(), params("{\"amount\":\"1000\",\"currency\":978}"));

    helper.resumeTokenizedOperation(reply, params("{\"amount\":\"1000\",\"currency\":978}"));

    assertError("Can't resume tokenized operation. No operation to resume");
  }

  @Test
  public void cancelTokenizedOperation_withACallback_cancelsAndReplies() throws Throwable {
    RecordingResume resume = new RecordingResume();
    helper.cardTokenized(resume, new CardTokenizationData());

    helper.cancelTokenizedOperation(reply, new JSONObject());

    assertTrue(resume.cancelled);
    assertSuccess("ok");
  }

  @Test
  public void executeDependantOperation_refund_executesARefundWithTheGivenValues() throws Throwable {
    RecordingDependantResume resume = new RecordingDependantResume();
    helper.dependantRefundReceived(AMOUNT, Currency.EUR, "tx-3", resume);

    helper.executeDependantOperation(reply, params(
        "{\"amount\":\"500\",\"currency\":978,\"originalTransactionId\":\"tx-3\",\"operation\":\"refund\"}"));

    DependantOperationDTO.Refund refund = (DependantOperationDTO.Refund) resume.executed;
    assertEquals(new BigInteger("500"), refund.getAmount().value());
    assertEquals("tx-3", refund.getOriginalGuid());
    assertSuccess("ok");
  }

  @Test
  public void executeDependantOperation_unknownOperation_throwsAndForgetsTheCallback() throws Throwable {
    helper.dependantRefundReceived(AMOUNT, Currency.EUR, "tx-4", new RecordingDependantResume());

    assertThrows(UnsupportedOperationException.class, () -> helper.executeDependantOperation(reply, params(
        "{\"amount\":\"500\",\"currency\":978,\"originalTransactionId\":\"tx-4\",\"operation\":\"sale\"}")));

    RecordingCallbackContext second = new RecordingCallbackContext();
    helper.executeDependantOperation(second, params(
        "{\"amount\":\"500\",\"currency\":978,\"originalTransactionId\":\"tx-4\",\"operation\":\"refund\"}"));
    assertEquals("\"Can't execute dependant operation. No dependant operation to resume\"", second.only().getMessage());
  }

  @Test
  public void connectionStatusChanged_withACallbackContext_sendsTheEventAndKeepsTheCallbackOpen() throws Exception {
    helper.callbackContext = reply;

    helper.connectionStatusChanged(ConnectionStatus.Connected, new Device());

    PluginResult result = reply.only();
    assertEquals(PluginResult.Status.OK.ordinal(), result.getStatus());
    assertTrue(result.getKeepCallback());
    assertEquals("connectionStatusChanged", new JSONObject(result.getMessage()).getString("event"));
  }

  @Test
  public void printSuccess_withoutACallbackContext_doesNotThrow() {
    try {
      helper.printSuccess();
    } catch (RuntimeException e) {
      fail("An event without a callback context must be dropped: " + e);
    }
  }
}
