package com.handpoint.cordova.json;

import com.handpoint.api.shared.Currency;
import java.math.BigInteger;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Reads the values that most transaction calls of the JavaScript API have in common.
 *
 * A key that is missing or has the wrong type gives a JSONException. Text that is not a number gives a
 * NumberFormatException. The callers depend on both, so keep them.
 */
public final class TransactionParams {

  private TransactionParams() {
  }

  public static BigInteger amount(JSONObject params) throws JSONException {
    return new BigInteger(params.getString("amount"));
  }

  public static Currency currency(JSONObject params) throws JSONException {
    return Currency.parse(params.getInt("currency"));
  }

  /** Missing or any text other than "true" (in any case) gives false. */
  public static boolean cardPresent(JSONObject params) {
    return params.optString("cardPresent", "false").equalsIgnoreCase("true");
  }

  /** Missing or any text other than "true" (in any case) gives false. */
  public static boolean tokenize(JSONObject params) {
    return params.optString("tokenize", "false").equalsIgnoreCase("true");
  }

  /** The key is written with a capital D: originalTransactionID. A missing key gives a JSONException. */
  public static String originalTransactionId(JSONObject params) throws JSONException {
    return params.getString("originalTransactionID");
  }

  /** Gives null if the key is missing. */
  public static BigInteger tipAmount(JSONObject params) throws JSONException {
    return params.has("tipAmount") ? new BigInteger(params.getString("tipAmount")) : null;
  }
}
