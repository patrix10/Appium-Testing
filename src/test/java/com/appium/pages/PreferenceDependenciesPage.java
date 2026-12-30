package com.appium.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class PreferenceDependenciesPage {

    private final AndroidDriver driver;

    private final By preferenceDependencies =
            By.xpath("//android.widget.TextView[@content-desc=\"3. Preference dependencies\"]");

    public PreferenceDependenciesPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public void openWiFiSettings() {
        driver.findElement(preferenceDependencies).click();
    }
}
