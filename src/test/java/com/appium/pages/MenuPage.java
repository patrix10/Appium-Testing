package com.appium.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class MenuPage {
    private final WebDriverWait wait;
    private final By loginOption = AppiumBy.accessibilityId("Login Menu Item");

    public MenuPage(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isLoginOptionDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(loginOption)).isDisplayed();
    }

    public void openLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginOption)).click();
    }
}
