package com.appium.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class ApiDemosPage {

    private final AndroidDriver driver;

    private final By preference = AppiumBy.accessibilityId("Preference");

    public ApiDemosPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public void openPreferenceDependencies() {
        driver.findElement(preference).click();
    }
}
