package com.handpoint.cordova.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.operations.OperationDto;
import com.handpoint.api.shared.operations.Operations;
import java.io.IOException;
import java.math.BigInteger;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class TokenizedResumePlannerTest {

  private static final BigInteger AMOUNT = new BigInteger("2000");

  private static JSONObject paramsWithOptions(String fixtureName) throws IOException, JSONException {
    return new JSONObject().put("options", new JSONObject(Fixtures.read(fixtureName)));
  }

  @Test
  public void plan_noStartedType_returnsASaleWithTheOptionsOfTheParams() throws Exception {
    OperationDto operation = TokenizedResumePlanner.plan(null, null, AMOUNT, Currency.EUR,
        paramsWithOptions("sale-tip-flags-off.json"));

    assertTrue(operation instanceof OperationDto.Sale);
    OperationDto.Sale sale = (OperationDto.Sale) operation;
    assertEquals(AMOUNT, sale.getAmount());
    assertEquals(Currency.EUR, sale.getCurrency());
    assertFalse(sale.getOptions().getTipConfiguration().isSkipEnabled());
  }

  @Test
  public void plan_startedSale_returnsASaleWithTheOptionsOfTheParams() throws Exception {
    OperationDto operation = TokenizedResumePlanner.plan(Operations.sale, null, AMOUNT, Currency.GBP,
        paramsWithOptions("sale-tip-flags-on.json"));

    assertTrue(operation instanceof OperationDto.Sale);
    assertTrue(((OperationDto.Sale) operation).getOptions().getTipConfiguration().isSkipEnabled());
  }

  @Test
  public void plan_startedRefund_returnsARefundWithTheStartedOriginalTransactionId() throws Exception {
    OperationDto operation = TokenizedResumePlanner.plan(Operations.refund, "tx-9", AMOUNT, Currency.EUR,
        paramsWithOptions("refund-options.json"));

    assertTrue(operation instanceof OperationDto.Refund);
    OperationDto.Refund refund = (OperationDto.Refund) operation;
    assertEquals("tx-9", refund.getOriginalTransactionID());
    assertEquals(AMOUNT, refund.getAmount());
  }

  @Test
  public void plan_startedPreAuthorization_throwsUnsupportedOperationException() {
    assertThrows(UnsupportedOperationException.class,
        () -> TokenizedResumePlanner.plan(Operations.preAuthorization, null, AMOUNT, Currency.EUR, new JSONObject()));
  }

  @Test
  public void plan_saleWithOptionsThatCannotBeRead_throwsJSONException() throws JSONException {
    JSONObject params = new JSONObject().put("options", new JSONObject().put("checkDuplicates", 1));

    assertThrows(JSONException.class,
        () -> TokenizedResumePlanner.plan(Operations.sale, null, AMOUNT, Currency.EUR, params));
  }
}
