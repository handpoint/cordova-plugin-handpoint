package com.handpoint.cordova;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import org.junit.Test;

/** The tests run on a JVM, where the PAX system manager cannot do its work. */
public class SysManagerWrapperTest {

  private final SysManagerWrapper wrapper = new SysManagerWrapper();

  @Test
  public void getDeviceInfo_withoutPaxHardware_returnsABeanWithoutHardwareData() {
    DeviceInfoBean info = wrapper.getDeviceInfo();

    assertNull(info.getSerialNumber());
    assertNull(info.getModel());
    assertNull(info.getCardReaderCapabilities());
    assertNull(info.getSimInfo());
    assertFalse(info.isDualSIM());
  }

  @Test
  public void screenAndBrightnessControls_withoutPaxHardware_doNotThrow() {
    try {
      wrapper.setBrightness(10);
      wrapper.turnOffScreen();
      wrapper.turnOnScreen();
      wrapper.turnOffScreenSaver();
      wrapper.turnOnScreenSaver();
    } catch (RuntimeException e) {
      fail("A control call must log the failure and not throw: " + e);
    }
  }
}
