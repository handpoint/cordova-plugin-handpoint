package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;

import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import java.util.Date;
import java.util.TimeZone;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class GsonUTCDateAdapterTest {

  // 2026-12-11T10:15:30Z
  private static final long INSTANT = 1796984130000L;

  private TimeZone originalZone;

  @Before
  public void setZone() {
    originalZone = TimeZone.getDefault();
    TimeZone.setDefault(TimeZone.getTimeZone("GMT+02:00"));
  }

  @After
  public void restoreZone() {
    TimeZone.setDefault(originalZone);
  }

  @Test
  public void serialize_inDefaultZonePlusTwo_writesLocalTimeNotUtc() {
    // The class name says UTC, but the format uses the default time zone of the device.
    GsonUTCDateAdapter adapter = new GsonUTCDateAdapter();

    assertEquals(new JsonPrimitive("20261211121530"), adapter.serialize(new Date(INSTANT), Date.class, null));
  }

  @Test
  public void deserialize_compactLocalTime_returnsTheInstant() {
    GsonUTCDateAdapter adapter = new GsonUTCDateAdapter();

    assertEquals(new Date(INSTANT), adapter.deserialize(new JsonPrimitive("20261211121530"), Date.class, null));
  }

  @Test
  public void deserialize_valueWrittenBySerialize_returnsTheSameInstant() {
    GsonUTCDateAdapter adapter = new GsonUTCDateAdapter();
    Date original = new Date(INSTANT);

    assertEquals(original, adapter.deserialize(adapter.serialize(original, Date.class, null), Date.class, null));
  }

  @Test(expected = JsonParseException.class)
  public void deserialize_textThatIsNotADate_throwsJsonParseException() {
    new GsonUTCDateAdapter().deserialize(new JsonPrimitive("not-a-date"), Date.class, null);
  }
}
