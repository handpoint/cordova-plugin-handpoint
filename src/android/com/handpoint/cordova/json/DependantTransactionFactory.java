package com.handpoint.cordova.json;

import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.dependantoperations.DependantOperationAmount;
import com.handpoint.api.shared.dependantoperations.DependantOperationDTO;
import java.math.BigInteger;

/**
 * Builds the SDK object for a dependant operation that the app runs: a refund or a reversal that the SDK asked for.
 * The existing SDK names use "operation" for the transaction type.
 */
public final class DependantTransactionFactory {

  private DependantTransactionFactory() {
  }

  /**
   * "refund" gives a Refund. "saleReversal" and "refundReversal" give a Reversal. Any other value gives an
   * UnsupportedOperationException.
   */
  public static DependantOperationDTO create(String transactionType, BigInteger amount, Currency currency,
      String originalTransactionId, boolean cardPresent) {
    switch (transactionType) {
      case "refund":
        return new DependantOperationDTO.Refund(new DependantOperationAmount(amount), currency, originalTransactionId);
      case "saleReversal":
      case "refundReversal":
        return new DependantOperationDTO.Reversal(new DependantOperationAmount(amount), currency,
            originalTransactionId, cardPresent);
      default:
        throw new UnsupportedOperationException("Execute not supported for operation: ");
    }
  }
}
