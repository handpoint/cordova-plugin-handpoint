package com.handpoint.cordova;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class CardReaderCapabilitiesBeanTest {

  @Test
  public void toJson_withAllFieldsSet_writesEachFieldUnderItsName() throws JSONException {
    CardReaderCapabilitiesBean bean = new CardReaderCapabilitiesBean();
    bean.setHasWifiModule(true);
    bean.setHasPrinterModule(true);
    bean.setHasPhysicalKeyboardModule(false);
    bean.setHasBattery(true);
    bean.setBatteryLevel(85);
    bean.setAndroidVersion("10");
    bean.setFirmwareVersion("1.2.3");
    bean.setManufacturer("PAX");

    JSONObject expected = new JSONObject()
        .put("hasWifiModule", true)
        .put("hasPrinterModule", true)
        .put("hasPhysicalKeyboardModule", false)
        .put("hasBattery", true)
        .put("batteryLevel", 85)
        .put("androidVersion", "10")
        .put("firmwareVersion", "1.2.3")
        .put("manufacturer", "PAX");
    JsonAssert.assertSameFlatObject(expected, bean.toJson());
  }

  @Test
  public void toJson_withNoFieldSet_writesFalseAndZeroAndNoText() throws JSONException {
    JSONObject expected = new JSONObject()
        .put("hasWifiModule", false)
        .put("hasPrinterModule", false)
        .put("hasPhysicalKeyboardModule", false)
        .put("hasBattery", false)
        .put("batteryLevel", 0);
    JsonAssert.assertSameFlatObject(expected, new CardReaderCapabilitiesBean().toJson());
  }
}
