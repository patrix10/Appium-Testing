package com.appium.ios.base;

import io.appium.java_client.ios.options.XCUITestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.StringReader;

public class IOSTestConfigTest {
    @Test
    public void createsOptionsAndSkipsBlankValues() {
        XCUITestOptions options = IOSTestConfig.read(new StringReader("""
                {"deviceName": "iPhone", "platformVersion": "17.0", "udid": "", "bundleId": "example.app"}
                """)).createOptions();
        Assert.assertEquals(options.getCapability("appium:automationName"), "XCuiTest");
        Assert.assertEquals(options.getCapability("appium:bundleId"), "example.app");
        Assert.assertNull(options.getCapability("appium:udid"));
        Assert.assertNull(options.getCapability("appium:app"));
    }

    @Test
    public void rejectsMissingDevice() {
        Assert.expectThrows(IllegalStateException.class,
                () -> IOSTestConfig.read(new StringReader("{\"bundleId\": \"example.app\"}")));
    }
}