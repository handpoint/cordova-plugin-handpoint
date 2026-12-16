package com.handpoint.cordova.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.dependantoperations.DependantOperationDTO;
import java.math.BigInteger;
import org.junit.Test;

public class DependantTransactionFactoryTest {

  private static final BigInteger AMOUNT = new BigInteger("500");

  @Test
  public void create_refund_returnsARefundWithTheGivenValues() {
    DependantOperationDTO dto = DependantTransactionFactory.create("refund", AMOUNT, Currency.EUR, "tx-1", true);

    assertTrue(dto instanceof DependantOperationDTO.Refund);
    DependantOperationDTO.Refund refund = (DependantOperationDTO.Refund) dto;
    assertEquals(AMOUNT, refund.getAmount().value());
    assertEquals(Currency.EUR, refund.getCurrency());
    assertEquals("tx-1", refund.getOriginalGuid());
  }

  @Test
  public void create_saleReversalWithCardPresent_returnsAReversalWithCardPresent() {
    DependantOperationDTO dto = DependantTransactionFactory.create("saleReversal", AMOUNT, Currency.GBP, "tx-2", true);

    assertTrue(dto instanceof DependantOperationDTO.Reversal);
    DependantOperationDTO.Reversal reversal = (DependantOperationDTO.Reversal) dto;
    assertEquals(AMOUNT, reversal.getAmount().value());
    assertEquals("tx-2", reversal.getOriginalGuid());
    assertTrue(reversal.getCardPresent());
  }

  @Test
  public void create_refundReversalWithoutCardPresent_returnsAReversalWithoutCardPresent() {
    DependantOperationDTO dto = DependantTransactionFactory.create("refundReversal", AMOUNT, Currency.EUR, "tx-3", false);

    assertTrue(dto instanceof DependantOperationDTO.Reversal);
    assertFalse(((DependantOperationDTO.Reversal) dto).getCardPresent());
  }

  @Test
  public void create_unknownTransactionType_throwsUnsupportedOperationException() {
    assertThrows(UnsupportedOperationException.class,
        () -> DependantTransactionFactory.create("sale", AMOUNT, Currency.EUR, "tx-4", false));
  }
}
