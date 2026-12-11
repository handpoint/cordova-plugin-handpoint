package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class DeviceInfoBeanTest {

  @Test
  public void toJson_withAllFieldsSet_nestsTheCapabilitiesAndWritesTheSimInfo() throws JSONException {
    CardReaderCapabilitiesBean capabilities = new CardReaderCapabilitiesBean();
    capabilities.setBatteryLevel(50);
    DeviceInfoBean bean = new DeviceInfoBean();
    bean.setSerialNumber("SN-1");
    bean.setModel("A920");
    bean.setCardReaderCapabilities(capabilities);
    bean.setSimInfo(new String[] {"sim-a", "sim-b"});
    bean.setDualSIM(true);
    bean.setSdkVersion("7.1");

    JSONObject json = new JSONObject(bean.toJson().toString());

    assertEquals("SN-1", json.getString("serialNumber"));
    assertEquals("A920", json.getString("model"));
    assertEquals(50, json.getJSONObject("cardReaderCapabilities").getInt("batteryLevel"));
    assertEquals("sim-b", json.getJSONArray("simInfo").getString(1));
    assertTrue(json.getBoolean("isDualSIM"));
    assertEquals("7.1", json.getString("sdkVersion"));
  }

  @Test
  public void toJson_withoutCapabilitiesAndSimInfo_writesNullForBoth() throws JSONException {
    JSONObject json = new DeviceInfoBean().toJson();

    assertTrue(json.has("cardReaderCapabilities") && json.isNull("cardReaderCapabilities"));
    assertTrue(json.has("simInfo") && json.isNull("simInfo"));
  }
}
