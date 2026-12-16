package com.handpoint.cordova.json;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.handpoint.api.shared.options.SaleOptions;
import java.io.IOException;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class SdkJsonFromParamsTest {

  @Test
  public void fromParams_withTheOptionsOfHipos_readsTheTipFlags() throws IOException, JSONException {
    JSONObject params = new JSONObject().put("options", new JSONObject(Fixtures.read("sale-tip-only-skip-on.json")));

    SaleOptions options = SdkJson.fromParams(params, SaleOptions.class);

    assertFalse(options.getTipConfiguration().isEnterAmountEnabled());
    assertTrue(options.getTipConfiguration().isSkipEnabled());
  }

  @Test
  public void fromParams_withoutOptionsKey_returnsTheSdkDefaults() throws JSONException {
    SaleOptions options = SdkJson.fromParams(new JSONObject().put("amount", "100"), SaleOptions.class);

    assertNotNull(options);
    assertTrue(options.getCheckDuplicates());
  }

  @Test
  public void fromParams_withOptionsThatCannotBeRead_throwsJSONExceptionWithoutTheValues() throws JSONException {
    JSONObject params = new JSONObject().put("options", new JSONObject().put("checkDuplicates", 1));

    JSONException error = assertThrows(JSONException.class, () -> SdkJson.fromParams(params, SaleOptions.class));

    assertTrue(error.getMessage().startsWith("Cannot read SaleOptions: "));
    assertFalse(error.getMessage().contains("checkDuplicates"));
  }
}
