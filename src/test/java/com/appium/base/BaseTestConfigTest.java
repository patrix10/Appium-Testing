package com.appium.base;

import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.Platform;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

public class BaseTestConfigTest {
    private static final String CONFIG = """
            {
              "appiumJs": "${APPDATA}/npm/appium.js",
              "serverIp": "127.0.0.2",
              "serverPort": 4724,
              "platformName": "Android",
              "automationName": "UiAutomator2",
              "deviceName": "Pixel",
              "udid": "test-serial",
              "platformVersion": "14",
              "app": "apps/demo.apk",
              "appWaitActivity": "example.MainActivity"
            }
            """;

    @Test
    public void readsSettingsAndCreatesOptions() {
        BaseTestConfig config = parse(CONFIG);
        Assert.assertEquals(config.appiumJs(), "C:\\Users\\test/npm/appium.js");
        Assert.assertEquals(config.serverIp(), "127.0.0.2");
        Assert.assertEquals(config.serverPort(), 4724);

        UiAutomator2Options options = config.createOptions();
        Assert.assertEquals(options.getCapability("platformName"), Platform.ANDROID);
        Assert.assertEquals(options.getCapability("appium:automationName"), "UiAutomator2");
        Assert.assertEquals(options.getCapability("appium:deviceName"), "Pixel");
        Assert.assertEquals(options.getCapability("appium:udid"), "test-serial");
        Assert.assertEquals(options.getCapability("appium:platformVersion"), "14");
        Assert.assertEquals(options.getCapability("appium:app"), new File("apps/demo.apk").getAbsolutePath());
        Assert.assertEquals(options.getCapability("appium:appWaitActivity"), "example.MainActivity");
    }

    @Test
    public void readsBundledConfiguration() throws Exception {
        InputStream input = getClass().getClassLoader().getResourceAsStream("appium-config.json");
        Assert.assertNotNull(input);
        try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            BaseTestConfig config = BaseTestConfig.read(reader, name -> "C:\\AppData");
            Assert.assertFalse(config.udid().isBlank());
            Assert.assertTrue(config.appiumJs().startsWith("C:\\AppData"));
            Assert.assertEquals(config.serverPort(), 4723);
        }
    }

    @Test
    public void rejectsInvalidSettings() {
        assertInvalid(CONFIG.replace("\"deviceName\": \"Pixel\"", "\"deviceName\": \" \""));
        assertInvalid(CONFIG.replace("\"udid\": \"test-serial\",", ""));
        assertInvalid(CONFIG.replace("\"serverPort\": 4724", "\"serverPort\": 65536"));
        assertInvalid(CONFIG.replace("\"serverPort\": 4724", "\"serverPort\": 2.5"));
        assertInvalid(CONFIG.replace("\"serverPort\": 4724", "\"serverPort\": \"4724\""));
        assertInvalid(CONFIG + "{}");
        assertInvalid("{bad json}");
    }

    @Test
    public void rejectsMissingEnvironmentVariable() {
        IllegalStateException error = Assert.expectThrows(IllegalStateException.class,
                () -> BaseTestConfig.read(new StringReader(CONFIG), name -> null));
        Assert.assertTrue(error.getMessage().contains("APPDATA"));
    }

    private static BaseTestConfig parse(String json) {
        return BaseTestConfig.read(new StringReader(json), name -> "C:\\Users\\test");
    }

    private static void assertInvalid(String json) {
        Assert.expectThrows(IllegalStateException.class, () -> parse(json));
    }
}
