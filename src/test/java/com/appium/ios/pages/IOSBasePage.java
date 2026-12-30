package com.appium.ios.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Map;

abstract class IOSBasePage {
    private static final int MAX_SWIPES = 8;
    protected final IOSDriver driver;
    protected final WebDriverWait wait;

    IOSBasePage(IOSDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected static By id(String accessibilityId) {
        return AppiumBy.accessibilityId(accessibilityId);
    }

    protected static By text(String label) {
        return AppiumBy.iOSNsPredicateString(
                "type == 'XCUIElementTypeStaticText' AND label == '" + label + "'");
    }

    protected static By button(String name) {
        return AppiumBy.iOSNsPredicateString(
                "type == 'XCUIElementTypeButton' AND name == '" + name + "' AND visible == 1");
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected boolean present(By locator) {
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        return true;
    }

    protected boolean gone(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void tap(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void replaceText(By locator, String value) {
        WebElement field = scrollTo(locator);
        field.click();
        field.clear();
        field.sendKeys(value);
        hideKeyboard();
    }

    protected WebElement scrollTo(By locator) {
        present(By.className("XCUIElementTypeApplication"));
        for (int swipe = 0; swipe < MAX_SWIPES; swipe++) {
            var elements = driver.findElements(locator);
            if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                return elements.get(0);
            }
            driver.executeScript("mobile: swipe", Map.of("direction", "up", "velocity", 600));
        }
        return visible(locator);
    }

    private void hideKeyboard() {
        try {
            driver.hideKeyboard();
        } catch (WebDriverException ignored) {
            // Not every iOS keyboard can be dismissed; scrollTo still brings the next element into view.
        }
    }
}