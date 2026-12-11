package com.handpoint.cordova.json;

import com.handpoint.api.shared.Currency;
import com.handpoint.api.shared.operations.OperationDto;
import com.handpoint.api.shared.operations.Operations;
import com.handpoint.api.shared.options.RefundOptions;
import com.handpoint.api.shared.options.SaleOptions;
import java.math.BigInteger;
import org.json.JSONException;
import org.json.JSONObject;

/** Decides which operation the SDK resumes after a card was tokenized. */
public final class TokenizedResumePlanner {

  private TokenizedResumePlanner() {
  }

  /**
   * A null startedType means that the plugin started no operation, so the operation comes from the cloud. Cloud
   * operations are always sales. A sale or a refund gives the matching operation with its options from params.
   * Any other type gives an UnsupportedOperationException.
   */
  public static OperationDto plan(Operations startedType, String startedOriginalTransactionId, BigInteger amount,
      Currency currency, JSONObject params) throws JSONException {
    if (startedType == null) {
      return new OperationDto.Sale(amount, currency, SdkJson.fromParams(params, SaleOptions.class));
    }
    switch (startedType) {
      case sale:
        return new OperationDto.Sale(amount, currency, SdkJson.fromParams(params, SaleOptions.class));
      case refund:
        return new OperationDto.Refund(amount, currency, startedOriginalTransactionId,
            SdkJson.fromParams(params, RefundOptions.class));
      default:
        throw new UnsupportedOperationException("Resume not supported for operation: ");
    }
  }
}
