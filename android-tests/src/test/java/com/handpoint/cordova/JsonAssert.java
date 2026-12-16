package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;

import java.util.Iterator;
import org.json.JSONException;
import org.json.JSONObject;

/** The Android org.json API has no similar method. This compares two flat JSON objects. */
final class JsonAssert {

  private JsonAssert() {
  }

  static void assertSameFlatObject(JSONObject expected, JSONObject actual) throws JSONException {
    assertEquals(expected.length(), actual.length());
    Iterator<String> keys = expected.keys();
    while (keys.hasNext()) {
      String key = keys.next();
      assertEquals(key, expected.get(key), actual.get(key));
    }
  }
}
