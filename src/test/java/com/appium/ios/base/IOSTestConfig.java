package com.appium.ios.base;

import com.google.gson.Gson;
import io.appium.java_client.ios.options.XCUITestOptions;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

record IOSTestConfig(String serverUrl, String deviceName, String udid, String platformVersion,
                     String app, String bundleId, String xcodeOrgId, String xcodeSigningId) {
    private static final String CONFIG_FILE = "ios-config.json";

    static IOSTestConfig load() {
        InputStream input = IOSTestConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE);
        if (input == null) {
            throw new IllegalStateException("Missing src/test/resources/" + CONFIG_FILE);
        }
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            return read(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + CONFIG_FILE, e);
        }
    }

    static IOSTestConfig read(Reader reader) {
        IOSTestConfig config = new Gson().fromJson(reader, IOSTestConfig.class);
        if (config == null || isBlank(config.deviceName) || isBlank(config.platformVersion)) {
            throw new IllegalStateException("Set deviceName and platformVersion in " + CONFIG_FILE);
        }
        if (isBlank(config.app) && isBlank(config.bundleId)) {
            throw new IllegalStateException("Set app or bundleId in " + CONFIG_FILE);
        }
        return config;
    }

    XCUITestOptions createOptions() {
        XCUITestOptions options = new XCUITestOptions();
        options.setDeviceName(deviceName);
        options.setPlatformVersion(platformVersion);
        // The page objects rely on English text.
        options.setLanguage("en");
        options.setLocale("en_US");
        if (!isBlank(udid)) {
            options.setUdid(udid);
        }
        if (!isBlank(app)) {
            options.setApp(app.contains("://") ? app : new File(app).getAbsolutePath());
        }
        if (!isBlank(bundleId)) {
            options.setBundleId(bundleId);
        }
        // Code signing is only needed for real devices.
        if (!isBlank(xcodeOrgId)) {
            options.setCapability("appium:xcodeOrgId", xcodeOrgId);
            options.setCapability("appium:xcodeSigningId", xcodeSigningId);
        }
        return options;
    }

    static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}