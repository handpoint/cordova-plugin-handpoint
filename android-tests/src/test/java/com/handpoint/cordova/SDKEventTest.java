package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.handpoint.api.shared.TenderType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.TimeZone;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class SDKEventTest {

  private static class Point {
    String label = "x";
    int count = 2;
  }

  private TimeZone originalZone;

  @Before
  public void setZone() {
    originalZone = TimeZone.getDefault();
    TimeZone.setDefault(TimeZone.getTimeZone("GMT+05:00"));
  }

  @After
  public void restoreZone() {
    TimeZone.setDefault(originalZone);
  }

  @Test
  public void toJSONObject_withoutData_hasTheEventNameAndEmptyData() throws JSONException {
    JSONObject json = new SDKEvent("connectionStatusChanged").toJSONObject();

    assertEquals("connectionStatusChanged", json.getString("event"));
    assertEquals(0, json.getJSONObject("data").length());
  }

  @Test
  public void put_stringWithLineSeparators_removesThem() throws JSONException {
    SDKEvent event = new SDKEvent("showMessage");

    event.put("text", "a b\\u2029c");

    assertEquals("abc", event.toJSONObject().getJSONObject("data").getString("text"));
  }

  @Test
  public void put_enum_writesItsToString() throws JSONException {
    SDKEvent event = new SDKEvent("endOfTransaction");

    event.put("tender", TenderType.DEBIT);

    assertEquals("Debit", event.toJSONObject().getJSONObject("data").getString("tender"));
  }

  @Test
  public void put_dateInDefaultZonePlusFive_writesUtcTime() throws JSONException {
    SDKEvent event = new SDKEvent("endOfTransaction");

    event.put("date", new Date(0));

    assertEquals("19700101000000", event.toJSONObject().getJSONObject("data").getString("date"));
  }

  @Test
  public void put_object_writesItsFieldsAsAJsonObject() throws JSONException {
    SDKEvent event = new SDKEvent("endOfTransaction");

    event.put("point", new Point());

    JSONObject point = event.toJSONObject().getJSONObject("data").getJSONObject("point");
    assertEquals("x", point.getString("label"));
    assertEquals(2, point.getInt("count"));
  }

  @Test
  public void put_collection_writesOneJsonObjectForEachElement() throws JSONException {
    SDKEvent event = new SDKEvent("endOfTransaction");

    event.put("points", new ArrayList<Point>(Arrays.asList(new Point(), new Point())));

    assertEquals(2, event.toJSONObject().getJSONObject("data").getJSONArray("points").length());
  }

  @Test
  public void put_collectionOfStrings_skipsTheKeyAndKeepsTheEvent() throws JSONException {
    // A string is not a JSON object, so the conversion fails. The failure is logged.
    SDKEvent event = new SDKEvent("endOfTransaction");

    event.put("words", new ArrayList<String>(Arrays.asList("x")));

    JSONObject json = event.toJSONObject();
    assertEquals("endOfTransaction", json.getString("event"));
    assertFalse(json.getJSONObject("data").has("words"));
  }

  @Test
  public void put_twoKeys_keepsBoth() throws JSONException {
    SDKEvent event = new SDKEvent("endOfTransaction");

    event.put("first", "a");
    event.put("second", "b");

    JSONObject data = event.toJSONObject().getJSONObject("data");
    assertTrue(data.has("first") && data.has("second"));
  }
}
