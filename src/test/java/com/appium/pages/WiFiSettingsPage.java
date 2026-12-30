package com.appium.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class WiFiSettingsPage {

    private final AndroidDriver driver;

    private final By wifiCheckbox = By.id("android:id/checkbox");
    private final By wifiPreference = By.xpath("(//android.widget.RelativeLayout)[2]");
    private final By alertTitle = By.id("android:id/alertTitle");
    private final By wifiNameInput = By.id("android:id/edit");
    private final By okButton = By.id("android:id/button1");

    public WiFiSettingsPage(AndroidDriver driver) {
        this.driver = driver;
    }

    public void enableWiFi() {
        driver.findElement(wifiCheckbox).click();
    }

    public void openWiFiPreferences() {
        driver.findElement(wifiPreference).click();
    }

    public String getAlertTitle() {
        return driver.findElement(alertTitle).getText();
    }

    public void enterWiFiName(String name) {
        driver.findElement(wifiNameInput).sendKeys(name);
    }

    public void confirm() {
        driver.findElement(okButton).click();
    }
}
