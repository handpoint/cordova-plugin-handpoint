package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;

import com.google.gson.JsonPrimitive;
import com.handpoint.api.shared.TenderType;
import org.junit.Test;

public class GsonTenderTypeAdapterTest {

  private final GsonTenderTypeAdapter adapter = new GsonTenderTypeAdapter();

  @Test
  public void serialize_debit_writesTheDisplayText() {
    assertEquals(new JsonPrimitive("Debit"), adapter.serialize(TenderType.DEBIT, TenderType.class, null));
  }

  @Test
  public void deserialize_enumName_returnsTheTenderType() {
    assertEquals(TenderType.CREDIT, adapter.deserialize(new JsonPrimitive("CREDIT"), TenderType.class, null));
  }

  @Test(expected = IllegalArgumentException.class)
  public void deserialize_displayTextWrittenBySerialize_throwsIllegalArgumentException() {
    // serialize writes the display text, and deserialize reads the enum name. The two do not match.
    adapter.deserialize(new JsonPrimitive("Debit"), TenderType.class, null);
  }
}
