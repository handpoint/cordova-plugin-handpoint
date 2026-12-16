package com.handpoint.cordova;

import com.google.gson.Gson;
import com.handpoint.api.shared.AuthenticationResponse;
import com.handpoint.api.shared.CardBrands;
import com.handpoint.api.shared.CardTokenizationData;
import com.handpoint.api.shared.ConnectionMethod;
import com.handpoint.api.shared.ConnectionStatus;
import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.Device;
import com.handpoint.api.shared.HardwareStatus;
import com.handpoint.api.shared.LogLevel;
import com.handpoint.api.shared.NetworkStatus;
import com.handpoint.api.shared.PrintError;
import com.handpoint.api.shared.SignatureRequest;
import com.handpoint.api.shared.StatusInfo;
import com.handpoint.api.shared.TransactionNotStartedData;
import com.handpoint.api.shared.TransactionResult;
import com.handpoint.api.shared.TransactionType;
import com.handpoint.api.shared.dependantoperations.ResumeDependantOperation;
import com.handpoint.api.shared.i18n.SupportedLocales;
import com.handpoint.api.shared.resumeoperation.ResumeCallback;
import java.math.BigInteger;
import java.util.List;

/**
 * Builds the event that the plugin sends to the JavaScript side for each callback of the SDK. The name of the
 * event and the keys of its data are the contract with the JavaScript API, so a change here changes that API.
 * Use "transaction type", not "operation", in a new name.
 */
public final class EventFactory {

  private static final Gson GSON = new Gson();
  private static final String TRANSACTION_RESULT = "transactionResult";
  private static final String DEVICE = "device";
  private static final String MESSAGE = "message";

  private EventFactory() {
  }

  public static SDKEvent endOfTransaction(TransactionResult transactionResult, Device device) {
    SDKEvent event = new SDKEvent("endOfTransaction");
    event.put(TRANSACTION_RESULT, transactionResult);
    event.put(DEVICE, device);
    return event;
  }

  public static SDKEvent deviceDiscoveryFinished(List<Device> devices) {
    SDKEvent event = new SDKEvent("deviceDiscoveryFinished");
    event.put("devices", devices);
    return event;
  }

  public static SDKEvent signatureRequired(SignatureRequest signatureRequest, Device device) {
    SDKEvent event = new SDKEvent("signatureRequired");
    event.put("merchantReceipt", signatureRequest.getMerchantReceipt());
    event.put(DEVICE, device);
    return event;
  }

  public static SDKEvent cardTokenized(ResumeCallback callback, CardTokenizationData cardTokenizationData) {
    SDKEvent event = new SDKEvent("cardTokenized");
    event.put("callback", callback);
    event.put("cardTokenizationData", cardTokenizationData);
    return event;
  }

  public static SDKEvent dependantRefundReceived(BigInteger amount, Currency currency, String originalTransactionId, ResumeDependantOperation resumeDependantOperation) {
    SDKEvent event = new SDKEvent("dependantRefundReceived");
    event.put("amount", amount.toString());
    event.put("currency", currency);
    event.put("originalTransactionId", originalTransactionId);
    event.put("resumeDependantOperation", resumeDependantOperation);
    return event;
  }

  public static SDKEvent dependantReversalReceived(String originalTransactionId, ResumeDependantOperation resumeDependantOperation, boolean cardPresent) {
    SDKEvent event = new SDKEvent("dependantReversalReceived");
    event.put("originalTransactionId", originalTransactionId);
    event.put("resumeDependantOperation", resumeDependantOperation);
    event.put("cardPresent", cardPresent);
    return event;
  }

  public static SDKEvent connectionStatusChanged(ConnectionStatus status, Device device) {
    SDKEvent event = new SDKEvent("connectionStatusChanged");
    event.put("status", status);
    event.put(DEVICE, device);
    return event;
  }

  public static SDKEvent networkStatusChanged(NetworkStatus networkStatus, Device device) {
    SDKEvent event = new SDKEvent("networkStatusChanged");
    event.put("networkStatus", networkStatus);
    event.put(DEVICE, device);
    return event;
  }

  public static SDKEvent currentTransactionStatus(StatusInfo info, Device device) {
    SDKEvent event = new SDKEvent("currentTransactionStatus");
    event.put("info", info);
    event.put(DEVICE, device);
    return event;
  }

  public static SDKEvent deviceLogsReady(String logs, Device device) {
    SDKEvent event = new SDKEvent("deviceLogsReady");
    event.put("logs", logs);
    event.put(DEVICE, device);
    return event;
  }

  public static SDKEvent onMessageLogged(LogLevel level, String message) {
    SDKEvent event = new SDKEvent("onMessageLogged");
    event.put("level", level);
    event.put(MESSAGE, message);
    return event;
  }

  public static SDKEvent receiptsReady(String guid, String merchantReceipt, String customerReceipt) {
    SDKEvent event = new SDKEvent("receiptsReady");
    event.put("merchantReceipt", merchantReceipt);
    event.put("customerReceipt", customerReceipt);
    event.put("guid", guid);
    return event;
  }

  public static SDKEvent receiptsUploaded(String guid, String merchantReceiptUrl, String customerReceiptUrl) {
    SDKEvent event = new SDKEvent("receiptsUploaded");
    event.put("merchantReceiptUrl", merchantReceiptUrl);
    event.put("customerReceiptUrl", customerReceiptUrl);
    event.put("guid", guid);
    return event;
  }

  public static SDKEvent transactionResultReady(TransactionResult transactionResult, Device device) {
    SDKEvent event = new SDKEvent("transactionResultReady");
    event.put(TRANSACTION_RESULT, transactionResult);
    event.put(DEVICE, device);
    return event;
  }

  public static SDKEvent transactionStarted(TransactionType type, BigInteger amount, Currency currency, String transactionReference) {
    SDKEvent event = new SDKEvent("transactionStarted");
    event.put("type", type.toString());
    event.put("amount", amount.toString());
    event.put("currency", currency.getAlpha());
    event.put("transactionReference", transactionReference);
    return event;
  }

  public static SDKEvent transactionNotStarted(TransactionNotStartedData data) {
    SDKEvent event = new SDKEvent("transactionNotStarted");
    event.put("transactionReference", data.getTransactionReference());
    event.put("errorCode", data.getErrorCode());
    event.put("errorDetail", data.getErrorDetail());
    return event;
  }

  public static SDKEvent authStatus(AuthenticationResponse authStatus) {
    SDKEvent event = new SDKEvent("authStatus");
    event.put("info", authStatus);
    return event;
  }

  public static SDKEvent showMessage(String message, boolean dismissible, int duration) {
    SDKEvent event = new SDKEvent("showMessage");
    event.put(MESSAGE, message);
    event.put("dismissible", Boolean.toString(dismissible));
    event.put("duration", String.valueOf(duration));
    return event;
  }

  public static SDKEvent hideMessage(String message) {
    SDKEvent event = new SDKEvent("hideMessage");
    event.put(MESSAGE, message);
    return event;
  }

  public static SDKEvent hardwareStatusChanged(HardwareStatus status, ConnectionMethod hardware) {
    SDKEvent event = new SDKEvent("hardwareStatusChanged");
    event.put("status", status);
    event.put("connectionMethod", hardware);
    return event;
  }

  public static SDKEvent printError(PrintError printError) {
    SDKEvent event = new SDKEvent("printError");
    event.put("error", printError);
    return event;
  }

  public static SDKEvent printSuccess() {
    return new SDKEvent("printSuccess");
  }

  public static SDKEvent reportResult(String report) {
    SDKEvent event = new SDKEvent("reportResult");
    event.put("htmlReport", report);
    return event;
  }

  public static SDKEvent cardLanguage(SupportedLocales locale) {
    SDKEvent event = new SDKEvent("cardLanguage");
    event.put("locale", locale);
    return event;
  }

  public static SDKEvent onKeyPressed(String key) {
    SDKEvent event = new SDKEvent("onKeyPressed");
    event.put("key", key);
    return event;
  }

  public static SDKEvent supportedCardBrands(List<? extends CardBrands> cardBrandsList) {
    SDKEvent event = new SDKEvent("supportedCardBrands");
    event.put("cardBrandsList", GSON.toJson(cardBrandsList));
    return event;
  }

  public static SDKEvent readCard(CardBrands usedCard) {
    SDKEvent event = new SDKEvent("readCard");
    event.put("usedCard", usedCard);
    return event;
  }

  public static SDKEvent webViewUpdated(boolean success) {
    SDKEvent event = new SDKEvent("webViewUpdated");
    event.put("success", Boolean.toString(success));
    return event;
  }

  public static SDKEvent enrich(TransactionResult transactionResult) {
    SDKEvent event = new SDKEvent("enrich");
    event.put(TRANSACTION_RESULT, transactionResult);
    return event;
  }

  public static SDKEvent controlCommand(String commandName, Object payload) {
    SDKEvent event = new SDKEvent("controlCommand");
    event.put("command", commandName);
    event.put("payload", payload);
    return event;
  }
}
