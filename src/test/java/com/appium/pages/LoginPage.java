package com.appium.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private final WebDriverWait wait;
    private final By title = By.id("com.saucelabs.mydemoapp.android:id/loginTV");
    private final By usernameInput = By.id("com.saucelabs.mydemoapp.android:id/nameET");
    private final By passwordInput = By.id("com.saucelabs.mydemoapp.android:id/passwordET");
    private final By loginButton = By.id("com.saucelabs.mydemoapp.android:id/loginBtn");

    public LoginPage(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(title)).isDisplayed();
    }

    public void enterUsername(String username) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(usernameInput));
        input.clear();
        input.sendKeys(username);
    }

    public String getUsername() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput)).getText();
    }

    public void enterPassword(String password) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(passwordInput));
        input.clear();
        input.sendKeys(password);
    }

    public boolean isPasswordEntered() {
        return !wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput)).getText().isEmpty();
    }

    public void submit() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
    }

    public boolean waitUntilClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(title));
    }
}
