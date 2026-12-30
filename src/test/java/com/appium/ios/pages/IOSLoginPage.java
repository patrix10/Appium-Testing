package com.appium.ios.pages;

import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;

public class IOSLoginPage extends IOSBasePage {
    private final By usernameInput = By.className("XCUIElementTypeTextField");
    private final By passwordInput = By.className("XCUIElementTypeSecureTextField");

    public IOSLoginPage(IOSDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return visible(passwordInput).isDisplayed();
    }

    public void enterUsername(String username) {
        replaceText(usernameInput, username);
    }

    public String getUsername() {
        return visible(usernameInput).getAttribute("value");
    }

    public void enterPassword(String password) {
        replaceText(passwordInput, password);
    }

    public boolean isPasswordEntered() {
        String value = visible(passwordInput).getAttribute("value");
        return value != null && !value.isEmpty();
    }

    public void submit() {
        tap(button("Login"));
    }

    public boolean waitUntilClosed() {
        return gone(passwordInput);
    }
}