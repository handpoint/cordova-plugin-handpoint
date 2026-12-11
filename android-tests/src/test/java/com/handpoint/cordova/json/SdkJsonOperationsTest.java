package com.handpoint.cordova.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.handpoint.api.shared.ReportConfiguration;
import com.handpoint.api.shared.agreements.Acquirer;
import com.handpoint.api.shared.agreements.Credential;
import com.handpoint.api.shared.options.MerchantAuthOptions;
import com.handpoint.api.shared.options.MoToOptions;
import com.handpoint.api.shared.options.Options;
import com.handpoint.api.shared.options.RefundOptions;
import com.handpoint.api.shared.options.SaleOptions;
import java.io.IOException;
import java.util.Arrays;
import org.junit.Test;

/** The operations other than the sale with tip. The fixtures are the payloads that hipos-app sends. */
public class SdkJsonOperationsTest {

  private static String fixture(String name) throws IOException {
    return Fixtures.read(name);
  }

  private static void assertCredentials(java.util.List<Credential> credentials) {
    assertEquals(3, credentials.size());
    assertEquals(Acquirer.POSTBRIDGE, credentials.get(0).getAcquirer());
    assertEquals("12345678", credentials.get(0).getMid());
    assertEquals("T1", credentials.get(0).getTid());
    assertEquals(Acquirer.INTERAC, credentials.get(1).getAcquirer());
    assertEquals("654987321", credentials.get(1).getMid());
    assertEquals("T2", credentials.get(1).getTid());
    assertEquals(Acquirer.SANDBOX, credentials.get(2).getAcquirer());
    assertEquals("85214", credentials.get(2).getMid());
    assertEquals("T3", credentials.get(2).getTid());
  }

  @Test
  public void saleKeepsTheMerchantCredentials() throws IOException {
    SaleOptions options = SdkJson.fromJson(fixture("sale-merchant-auth.json"), SaleOptions.class);

    assertEquals("ref-1", options.getCustomerReference());
    assertCredentials(options.getMerchantAuth());
  }

  @Test
  public void reversalKeepsTheMerchantCredentials() throws IOException {
    MerchantAuthOptions options = SdkJson.fromJson(fixture("reversal-merchant-auth.json"), MerchantAuthOptions.class);

    assertCredentials(options.getMerchantAuth());
  }

  @Test
  public void optionsKeepTheCustomerReference() {
    Options options = SdkJson.fromJson("{\"customerReference\":\"ref-1\"}", Options.class);

    assertEquals("ref-1", options.getCustomerReference());
  }

  @Test
  public void motoKeepsTheChannelAndTheFlags() throws IOException {
    MoToOptions options = SdkJson.fromJson(fixture("moto-options.json"), MoToOptions.class);

    assertEquals("TO", options.getChannel().name());
    assertFalse(options.getTokenize());
    assertTrue(options.getCheckDuplicates());
    assertEquals("ref-1", options.getCustomerReference());
  }

  @Test
  public void refundKeepsTheFlags() throws IOException {
    RefundOptions options = SdkJson.fromJson(fixture("refund-options.json"), RefundOptions.class);

    assertFalse(options.getCheckDuplicates());
    assertTrue(options.getPinBypass());
    assertTrue(options.getSignatureBypass());
  }

  @Test
  public void refundWithoutFlagsKeepsTheSdkDefaults() {
    RefundOptions options = SdkJson.fromJson("{}", RefundOptions.class);

    assertTrue(options.getCheckDuplicates());
    assertFalse(options.getPinBypass());
    assertFalse(options.getSignatureBypass());
  }

  @Test
  public void reportConfigurationKeepsTheFields() throws IOException {
    ReportConfiguration configuration = SdkJson.fromJson(fixture("report-configuration.json"), ReportConfiguration.class);

    assertEquals("2026-12-01", configuration.getStartDate());
    assertEquals("2026-12-10", configuration.getEndDate());
    assertEquals("Europe/Madrid", configuration.getTimeZone());
    assertEquals(Arrays.asList("A1", "B2"), configuration.getTerminalSerialNumber());
  }

  @Test
  public void emptyObjectGivesTheSdkDefaultsForEveryClass() {
    assertFalse(SdkJson.fromJson("{}", MoToOptions.class).getCheckDuplicates());
    assertFalse(SdkJson.fromJson("{}", MoToOptions.class).getTokenize());
    assertEquals("", SdkJson.fromJson("{}", Options.class).getCustomerReference());
    assertEquals(0, SdkJson.fromJson("{}", MerchantAuthOptions.class).getMerchantAuth().size());
    assertNotNull(SdkJson.fromJson("{}", ReportConfiguration.class));
  }

  @Test
  public void invalidJsonIsRejectedForEveryKindOfClass() {
    assertThrows(SdkJson.InvalidOptionsException.class, () -> SdkJson.fromJson("not json", MerchantAuthOptions.class));
    assertThrows(SdkJson.InvalidOptionsException.class, () -> SdkJson.fromJson("not json", ReportConfiguration.class));
  }
}
