package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;

import com.google.gson.JsonPrimitive;
import com.handpoint.api.shared.PaymentScenario;
import org.junit.Test;

public class GsonPaymentScenarioAdapterTest {

  private final GsonPaymentScenarioAdapter adapter = new GsonPaymentScenarioAdapter();

  @Test
  public void serialize_chipContactless_writesTheScenarioName() {
    assertEquals(new JsonPrimitive("CHIPCONTACTLESS"),
        adapter.serialize(PaymentScenario.CHIPCONTACTLESS, PaymentScenario.class, null));
  }

  @Test
  public void deserialize_moto_returnsTheScenario() {
    assertEquals(PaymentScenario.MOTO, adapter.deserialize(new JsonPrimitive("MOTO"), PaymentScenario.class, null));
  }

  @Test
  public void deserialize_unknownName_returnsUnknown() {
    assertEquals(PaymentScenario.UNKNOWN,
        adapter.deserialize(new JsonPrimitive("bogus"), PaymentScenario.class, null));
  }
}
