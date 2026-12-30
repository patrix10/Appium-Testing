package com.appium.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CatalogPage {
    private static final String APP_ID = "com.saucelabs.mydemoapp.android";
    private final WebDriverWait wait;
    private final By menuButton = AppiumBy.accessibilityId("View menu");
    private final By productsTitle = By.id(APP_ID + ":id/productTV");
    private final String scrollToProduct = "new UiScrollable(new UiSelector().resourceId(\""
            + APP_ID + ":id/scrollView\")).scrollIntoView(new UiSelector().text(\"%s\"))";

    public CatalogPage(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(productsTitle)).isDisplayed();
    }

    public void openMenu() {
        wait.until(ExpectedConditions.elementToBeClickable(menuButton)).click();
    }

    public void openProduct(String productName) {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                AppiumBy.androidUIAutomator(scrollToProduct.formatted(productName))));
        By productImage = By.xpath("//android.widget.TextView[@resource-id='" + APP_ID
                + ":id/titleTV' and @text='" + productName
                + "']/preceding-sibling::android.widget.ImageView[@resource-id='"
                + APP_ID + ":id/productIV']");
        wait.until(ExpectedConditions.elementToBeClickable(productImage)).click();
    }
}
