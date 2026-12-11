package com.handpoint.cordova.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.handpoint.api.shared.Currency;
import java.math.BigInteger;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class TransactionParamsTest {

  @Test
  public void amount_numericText_returnsTheNumber() throws JSONException {
    assertEquals(new BigInteger("1250"), TransactionParams.amount(new JSONObject().put("amount", "1250")));
  }

  @Test
  public void amount_missingKey_throwsJSONException() {
    assertThrows(JSONException.class, () -> TransactionParams.amount(new JSONObject()));
  }

  @Test
  public void amount_textThatIsNotANumber_throwsNumberFormatException() throws JSONException {
    JSONObject params = new JSONObject().put("amount", "12.50");

    assertThrows(NumberFormatException.class, () -> TransactionParams.amount(params));
  }

  @Test
  public void currency_isoNumericCode_returnsTheCurrency() throws JSONException {
    assertEquals(Currency.EUR, TransactionParams.currency(new JSONObject().put("currency", 978)));
  }

  @Test
  public void currency_missingKey_throwsJSONException() {
    assertThrows(JSONException.class, () -> TransactionParams.currency(new JSONObject()));
  }

  @Test
  public void cardPresent_trueInUpperCase_returnsTrue() throws JSONException {
    assertTrue(TransactionParams.cardPresent(new JSONObject().put("cardPresent", "TRUE")));
  }

  @Test
  public void cardPresent_missingKey_returnsFalse() {
    assertFalse(TransactionParams.cardPresent(new JSONObject()));
  }

  @Test
  public void cardPresent_textOtherThanTrue_returnsFalse() throws JSONException {
    assertFalse(TransactionParams.cardPresent(new JSONObject().put("cardPresent", "yes")));
  }

  @Test
  public void tokenize_trueInMixedCase_returnsTrue() throws JSONException {
    assertTrue(TransactionParams.tokenize(new JSONObject().put("tokenize", "True")));
  }

  @Test
  public void tokenize_missingKey_returnsFalse() {
    assertFalse(TransactionParams.tokenize(new JSONObject()));
  }

  @Test
  public void originalTransactionId_keyWithCapitalD_returnsTheValue() throws JSONException {
    JSONObject params = new JSONObject().put("originalTransactionID", "tx-1");

    assertEquals("tx-1", TransactionParams.originalTransactionId(params));
  }

  @Test
  public void originalTransactionId_keyWithSmallD_throwsJSONException() throws JSONException {
    JSONObject params = new JSONObject().put("originalTransactionId", "tx-1");

    assertThrows(JSONException.class, () -> TransactionParams.originalTransactionId(params));
  }

  @Test
  public void originalTransactionId_emptyText_returnsTheEmptyText() throws JSONException {
    assertEquals("", TransactionParams.originalTransactionId(new JSONObject().put("originalTransactionID", "")));
  }

  @Test
  public void tipAmount_numericText_returnsTheNumber() throws JSONException {
    assertEquals(new BigInteger("150"), TransactionParams.tipAmount(new JSONObject().put("tipAmount", "150")));
  }

  @Test
  public void tipAmount_missingKey_returnsNull() throws JSONException {
    assertNull(TransactionParams.tipAmount(new JSONObject()));
  }
}
