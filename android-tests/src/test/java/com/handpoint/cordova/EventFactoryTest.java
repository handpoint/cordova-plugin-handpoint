package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;

import com.handpoint.api.shared.AuthenticationResponse;
import com.handpoint.api.shared.CardBrands;
import com.handpoint.api.shared.CardTokenizationData;
import com.handpoint.api.shared.ConnectionMethod;
import com.handpoint.api.shared.ConnectionStatus;
import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.CustomDataCallback;
import com.handpoint.api.shared.Device;
import com.handpoint.api.shared.DeviceStatus;
import com.handpoint.api.shared.HardwareStatus;
import com.handpoint.api.shared.LogLevel;
import com.handpoint.api.shared.NetworkStatus;
import com.handpoint.api.shared.PrintError;
import com.handpoint.api.shared.SignatureRequest;
import com.handpoint.api.shared.StatusInfo;
import com.handpoint.api.shared.TransactionNotStartedCode;
import com.handpoint.api.shared.TransactionNotStartedData;
import com.handpoint.api.shared.TransactionResult;
import com.handpoint.api.shared.TransactionType;
import com.handpoint.api.shared.dependantoperations.DependantOperationDTO;
import com.handpoint.api.shared.dependantoperations.ResumeDependantOperation;
import com.handpoint.api.shared.i18n.SupportedLocales;
import com.handpoint.api.shared.operations.OperationDto;
import com.handpoint.api.shared.resumeoperation.ResumeCallback;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.TreeSet;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

/**
 * The name of an event and the keys of its data are the contract with the JavaScript API of the plugin. The
 * expected names and keys are the ones that HandpointHelper used before EventFactory existed.
 */
public class EventFactoryTest {

  /** A named class, because Gson does not write an anonymous class. */
  public static class FakeResumeCallback implements ResumeCallback {
    @Override
    public void resume(OperationDto operation) {
      // Not used by the tests.
    }

    @Override
    public void finishWithoutCardOperation() {
      // Not used by the tests.
    }

    @Override
    public void cancel() {
      // Not used by the tests.
    }
  }

  public static class FakeResumeDependantOperation implements ResumeDependantOperation {
    @Override
    public void executeDependantOperation(DependantOperationDTO operation) {
      // Not used by the tests.
    }

    @Override
    public void finishWithoutCardOperation() {
      // Not used by the tests.
    }

    @Override
    public void cancel() {
      // Not used by the tests.
    }
  }

  public static class FakeCustomDataCallback implements CustomDataCallback {
    @Override
    public void resume(com.handpoint.api.shared.CustomData customData) {
      // Not used by the tests.
    }
  }

  private static void assertEvent(SDKEvent event, String name, String... dataKeys) throws JSONException {
    JSONObject json = event.toJSONObject();
    assertEquals(name, json.getString("event"));
    TreeSet<String> actual = new TreeSet<>();
    Iterator<String> keys = json.getJSONObject("data").keys();
    while (keys.hasNext()) {
      actual.add(keys.next());
    }
    assertEquals(new TreeSet<>(Arrays.asList(dataKeys)), actual);
  }

  private static JSONObject dataOf(SDKEvent event) throws JSONException {
    return event.toJSONObject().getJSONObject("data");
  }

  @Test
  public void endOfTransaction_hasTheTransactionResultAndTheDevice() throws JSONException {
    assertEvent(EventFactory.endOfTransaction(new TransactionResult(), new Device()), "endOfTransaction",
        "transactionResult", "device");
  }

  @Test
  public void deviceDiscoveryFinished_hasTheDevices() throws JSONException {
    assertEvent(EventFactory.deviceDiscoveryFinished(Arrays.asList(new Device(), new Device())),
        "deviceDiscoveryFinished", "devices");
  }

  @Test
  public void signatureRequired_hasTheMerchantReceiptAndTheDevice() throws JSONException {
    HashMap<String, String> receipt = new HashMap<>();
    receipt.put("merchantReceipt", "receipt text");

    SDKEvent event = EventFactory.signatureRequired(new SignatureRequest(receipt), new Device());

    assertEvent(event, "signatureRequired", "merchantReceipt", "device");
  }

  @Test
  public void cardTokenized_hasTheCallbackAndTheTokenizationData() throws JSONException {
    assertEvent(EventFactory.cardTokenized(new FakeResumeCallback(), new CardTokenizationData()), "cardTokenized",
        "callback", "cardTokenizationData");
  }

  @Test
  public void dependantRefundReceived_writesTheAmountAsText() throws JSONException {
    SDKEvent event = EventFactory.dependantRefundReceived(new BigInteger("500"), Currency.EUR, "tx-1",
        new FakeResumeDependantOperation());

    assertEvent(event, "dependantRefundReceived", "amount", "currency", "originalTransactionId",
        "resumeDependantOperation");
    assertEquals("500", dataOf(event).getString("amount"));
  }

  @Test
  public void dependantReversalReceived_withCardPresent_doesNotSendTheFlag() throws JSONException {
    // SDKEvent.put cannot write a boolean, so it logs the error and drops the key. The JavaScript side never gets it.
    SDKEvent event = EventFactory.dependantReversalReceived("tx-2", new FakeResumeDependantOperation(), true);

    assertEvent(event, "dependantReversalReceived", "originalTransactionId", "resumeDependantOperation");
  }

  @Test
  public void connectionStatusChanged_hasTheStatusAndTheDevice() throws JSONException {
    SDKEvent event = EventFactory.connectionStatusChanged(ConnectionStatus.Connected, new Device());

    assertEvent(event, "connectionStatusChanged", "status", "device");
    assertEquals("Connected", dataOf(event).getString("status"));
  }

  @Test
  public void networkStatusChanged_hasTheNetworkStatusAndTheDevice() throws JSONException {
    assertEvent(EventFactory.networkStatusChanged(NetworkStatus.Online, new Device()), "networkStatusChanged",
        "networkStatus", "device");
  }

  @Test
  public void currentTransactionStatus_hasTheInfoAndTheDevice() throws JSONException {
    StatusInfo info = new StatusInfo(true, StatusInfo.Status.values()[0], SupportedLocales.en_US, "message",
        new DeviceStatus("a", "b", "c", "d", "e", "f", "g", "h", "i"), Collections.emptyMap());

    assertEvent(EventFactory.currentTransactionStatus(info, new Device()), "currentTransactionStatus", "info",
        "device");
  }

  @Test
  public void deviceLogsReady_hasTheLogsAndTheDevice() throws JSONException {
    assertEvent(EventFactory.deviceLogsReady("log text", new Device()), "deviceLogsReady", "logs", "device");
  }

  @Test
  public void onMessageLogged_hasTheLevelAndTheMessage() throws JSONException {
    assertEvent(EventFactory.onMessageLogged(LogLevel.Info, "hello"), "onMessageLogged", "level", "message");
  }

  @Test
  public void receiptsReady_hasTheTwoReceiptsAndTheGuid() throws JSONException {
    SDKEvent event = EventFactory.receiptsReady("guid-1", "merchant", "customer");

    assertEvent(event, "receiptsReady", "merchantReceipt", "customerReceipt", "guid");
    assertEquals("guid-1", dataOf(event).getString("guid"));
  }

  @Test
  public void receiptsUploaded_hasTheTwoUrlsAndTheGuid() throws JSONException {
    assertEvent(EventFactory.receiptsUploaded("guid-2", "https://m", "https://c"), "receiptsUploaded",
        "merchantReceiptUrl", "customerReceiptUrl", "guid");
  }

  @Test
  public void transactionResultReady_hasTheTransactionResultAndTheDevice() throws JSONException {
    assertEvent(EventFactory.transactionResultReady(new TransactionResult(), new Device()),
        "transactionResultReady", "transactionResult", "device");
  }

  @Test
  public void transactionStarted_writesTheTypeAndTheCurrencyAsText() throws JSONException {
    SDKEvent event = EventFactory.transactionStarted(TransactionType.SALE, new BigInteger("1000"), Currency.EUR,
        "ref-1");

    assertEvent(event, "transactionStarted", "type", "amount", "currency", "transactionReference");
    assertEquals("1000", dataOf(event).getString("amount"));
    assertEquals("EUR", dataOf(event).getString("currency"));
  }

  @Test
  public void transactionNotStarted_hasTheReferenceTheCodeAndTheDetail() throws JSONException {
    TransactionNotStartedData data = new TransactionNotStartedData("ref-2", TransactionNotStartedCode.TERMINAL_BUSY,
        "busy");

    assertEvent(EventFactory.transactionNotStarted(data), "transactionNotStarted", "transactionReference",
        "errorCode", "errorDetail");
  }

  @Test
  public void authStatus_hasTheInfo() throws JSONException {
    assertEvent(EventFactory.authStatus(new AuthenticationResponse("ok")), "authStatus", "info");
  }

  @Test
  public void showMessage_writesTheFlagAndTheDurationAsText() throws JSONException {
    SDKEvent event = EventFactory.showMessage("Please wait", true, 3);

    assertEvent(event, "showMessage", "message", "dismissible", "duration");
    assertEquals("true", dataOf(event).getString("dismissible"));
    assertEquals("3", dataOf(event).getString("duration"));
  }

  @Test
  public void hideMessage_hasTheMessage() throws JSONException {
    assertEvent(EventFactory.hideMessage("Please wait"), "hideMessage", "message");
  }

  @Test
  public void hardwareStatusChanged_hasTheStatusAndTheConnectionMethod() throws JSONException {
    assertEvent(EventFactory.hardwareStatusChanged(HardwareStatus.ON, ConnectionMethod.BLUETOOTH),
        "hardwareStatusChanged", "status", "connectionMethod");
  }

  @Test
  public void printError_hasTheError() throws JSONException {
    assertEvent(EventFactory.printError(PrintError.None), "printError", "error");
  }

  @Test
  public void printSuccess_hasNoData() throws JSONException {
    assertEvent(EventFactory.printSuccess(), "printSuccess");
  }

  @Test
  public void reportResult_hasOnlyTheHtmlReport() throws JSONException {
    assertEvent(EventFactory.reportResult("<html></html>"), "reportResult", "htmlReport");
  }

  @Test
  public void cardLanguage_hasTheLocale() throws JSONException {
    assertEvent(EventFactory.cardLanguage(SupportedLocales.en_US), "cardLanguage", "locale");
  }

  @Test
  public void onKeyPressed_hasTheKey() throws JSONException {
    assertEvent(EventFactory.onKeyPressed("ENTER"), "onKeyPressed", "key");
  }

  @Test
  public void supportedCardBrands_writesTheListAsJsonText() throws JSONException {
    SDKEvent event = EventFactory.supportedCardBrands(Arrays.asList(CardBrands.VISA, CardBrands.AMEX));

    assertEvent(event, "supportedCardBrands", "cardBrandsList");
    assertEquals("[\"VISA\",\"AMEX\"]", dataOf(event).getString("cardBrandsList"));
  }

  @Test
  public void readCard_hasTheUsedCard() throws JSONException {
    assertEvent(EventFactory.readCard(CardBrands.VISA), "readCard", "usedCard");
  }

  @Test
  public void webViewUpdated_writesTheResultAsText() throws JSONException {
    SDKEvent event = EventFactory.webViewUpdated(true);

    assertEvent(event, "webViewUpdated", "success");
    assertEquals("true", dataOf(event).getString("success"));
  }

  @Test
  public void enrich_hasTheTransactionResult() throws JSONException {
    assertEvent(EventFactory.enrich(new TransactionResult()), "enrich", "transactionResult");
  }

  @Test
  public void controlCommand_hasTheCommandAndThePayload() throws JSONException {
    assertEvent(EventFactory.controlCommand("setLocale", new HashMap<String, String>()), "controlCommand",
        "command", "payload");
  }
}
