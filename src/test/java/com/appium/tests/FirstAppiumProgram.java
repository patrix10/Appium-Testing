package com.appium.tests;

import com.appium.base.BaseTest;
import com.appium.pages.ApiDemosPage;
import com.appium.pages.PreferenceDependenciesPage;
import com.appium.pages.WiFiSettingsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FirstAppiumProgram extends BaseTest {

    @Test(enabled = false, description = "Requires the ApiDemos app")
    public void configureWiFiPreference() {
        ApiDemosPage apiDemosPage = new ApiDemosPage(driver);

        apiDemosPage.openPreferenceDependencies();

        PreferenceDependenciesPage dependenciesPage =
                new PreferenceDependenciesPage(driver);
        dependenciesPage.openWiFiSettings();

        WiFiSettingsPage wiFiSettingsPage =
                new WiFiSettingsPage(driver);

        wiFiSettingsPage.enableWiFi();
        wiFiSettingsPage.openWiFiPreferences();

        Assert.assertEquals(wiFiSettingsPage.getAlertTitle(), "WiFi settings");

        wiFiSettingsPage.enterWiFiName("PratikWifi");
        wiFiSettingsPage.confirm();
    }
}
