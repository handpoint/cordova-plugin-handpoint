package com.handpoint.cordova.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.handpoint.api.shared.TipConfiguration;
import com.handpoint.api.shared.options.RefundOptions;
import com.handpoint.api.shared.options.SaleOptions;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.Test;

/**
 * The fixtures are the option payloads that hipos-app sends to the plugin. The expected values are
 * the values that the SDK defines for these payloads.
 */
public class SdkJsonTest {

  private static String fixture(String name) throws IOException {
    try (InputStream in = SdkJsonTest.class.getResourceAsStream("/fixtures/" + name)) {
      assertNotNull("missing fixture " + name, in);
      byte[] bytes = new byte[in.available()];
      int read = in.read(bytes);
      return new String(bytes, 0, read, StandardCharsets.UTF_8);
    }
  }

  @Test
  public void saleWithBothTipFlagsOffKeepsBothOff() throws IOException {
    SaleOptions options = SdkJson.fromJson(fixture("sale-tip-flags-off.json"), SaleOptions.class);

    TipConfiguration tip = options.getTipConfiguration();
    assertFalse(tip.isEnterAmountEnabled());
    assertFalse(tip.isSkipEnabled());
    assertEquals(Arrays.asList(18, 20, 23), tip.getTipPercentages());
    assertEquals("Tip Menu", tip.getHeaderName());
  }

  @Test
  public void saleWithBothTipFlagsOnKeepsBothOn() throws IOException {
    SaleOptions options = SdkJson.fromJson(fixture("sale-tip-flags-on.json"), SaleOptions.class);

    assertTrue(options.getTipConfiguration().isEnterAmountEnabled());
    assertTrue(options.getTipConfiguration().isSkipEnabled());
  }

  @Test
  public void saleWithOnlySkipOnKeepsOnlySkipOn() throws IOException {
    SaleOptions options = SdkJson.fromJson(fixture("sale-tip-only-skip-on.json"), SaleOptions.class);

    assertFalse(options.getTipConfiguration().isEnterAmountEnabled());
    assertTrue(options.getTipConfiguration().isSkipEnabled());
  }

  @Test
  public void tipFlagsMissingKeepTheSdkDefault() {
    SaleOptions options = SdkJson.fromJson("{\"tipConfiguration\":{\"tipPercentages\":[10]}}", SaleOptions.class);

    assertTrue(options.getTipConfiguration().isEnterAmountEnabled());
    assertTrue(options.getTipConfiguration().isSkipEnabled());
  }

  @Test
  public void saleWithoutTipHasNoTipConfiguration() throws IOException {
    SaleOptions options = SdkJson.fromJson(fixture("sale-no-tip.json"), SaleOptions.class);

    assertNull(options.getTipConfiguration());
    assertTrue(options.getCheckDuplicates());
  }

  @Test
  public void emptyObjectGivesTheSdkDefaults() {
    SaleOptions options = SdkJson.fromJson("{}", SaleOptions.class);

    assertNotNull(options);
    assertTrue(options.getCheckDuplicates());
  }

  @Test
  public void unknownKeyIsIgnored() {
    SaleOptions options = SdkJson.fromJson("{\"checkDuplicates\":false,\"someNewKey\":1}", SaleOptions.class);

    assertNotNull(options);
    assertFalse(options.getCheckDuplicates());
  }

  @Test
  public void invalidJsonGivesNull() {
    assertNull(SdkJson.fromJson("not json", SaleOptions.class));
  }

  @Test
  public void classWithoutSdkSerializerIsReadWithGson() {
    RefundOptions options = SdkJson.fromJson("{\"checkDuplicates\":false}", RefundOptions.class);

    assertNotNull(options);
    assertFalse(options.getCheckDuplicates());
  }
}
