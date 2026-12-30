package com.appium.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ProductOverviewPage {
    private static final String APP_ID = "com.saucelabs.mydemoapp.android";
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final By addToCartButton = AppiumBy.accessibilityId("Tap to add product to cart");
    private final By quantity = By.id(APP_ID + ":id/noTV");
    private final By increaseQuantity = AppiumBy.accessibilityId("Increase item quantity");
    private final By decreaseQuantity = AppiumBy.accessibilityId("Decrease item quantity");
    private final By cartCount = By.id(APP_ID + ":id/cartTV");
    private final By cartButton = AppiumBy.accessibilityId("View cart");

    public ProductOverviewPage(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(addToCartButton)).isDisplayed();
    }

    public int getQuantity() {
        return Integer.parseInt(wait.until(ExpectedConditions.visibilityOfElementLocated(quantity)).getText());
    }

    public void setQuantity(int targetQuantity) {
        if (targetQuantity < 1) {
            throw new IllegalArgumentException("Product quantity must be at least one");
        }

        int currentQuantity = getQuantity();
        while (currentQuantity != targetQuantity) {
            boolean increase = currentQuantity < targetQuantity;
            currentQuantity += increase ? 1 : -1;
            wait.until(ExpectedConditions.elementToBeClickable(
                    increase ? increaseQuantity : decreaseQuantity)).click();
            wait.until(ExpectedConditions.textToBe(quantity, Integer.toString(currentQuantity)));
        }
    }

    public void addToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(addToCartButton)).click();
    }

    public int getCartCount() {
        return Integer.parseInt(wait.until(ExpectedConditions.visibilityOfElementLocated(cartCount)).getText());
    }

    public void returnToCatalog() {
        driver.navigate().back();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(APP_ID + ":id/scrollView")));
    }

    public void openCart() {
        wait.until(ExpectedConditions.elementToBeClickable(cartButton)).click();
    }
}
