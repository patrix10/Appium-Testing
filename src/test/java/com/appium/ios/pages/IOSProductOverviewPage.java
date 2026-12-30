package com.appium.ios.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class IOSProductOverviewPage extends IOSBasePage {
    private final By quantity = id("Amount");
    private final By cartCount = AppiumBy.xpath("//XCUIElementTypeButton[@name='Cart-tab-item']/.."
            + "//XCUIElementTypeStaticText[translate(@name,'0123456789','')='']");

    public IOSProductOverviewPage(IOSDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return present(id("ProductDetails-screen"));
    }

    public int getQuantity() {
        return Integer.parseInt(scrollTo(quantity).getText());
    }

    public void setQuantity(int targetQuantity) {
        if (targetQuantity < 1) {
            throw new IllegalArgumentException("Product quantity must be at least one");
        }
        int currentQuantity = getQuantity();
        while (currentQuantity != targetQuantity) {
            boolean increase = currentQuantity < targetQuantity;
            currentQuantity += increase ? 1 : -1;
            tap(id(increase ? "AddPlus Icons" : "SubtractMinus Icons"));
            wait.until(ExpectedConditions.textToBe(quantity, Integer.toString(currentQuantity)));
        }
    }

    public void addToCart() {
        scrollTo(id("AddToCart")).click();
    }

    public int getCartCount() {
        return Integer.parseInt(visible(cartCount).getText());
    }

    public void returnToCatalog() {
        tap(id("Catalog-tab-item"));
        present(id("Catalog-screen"));
    }

    public void openCart() {
        tap(id("Cart-tab-item"));
    }
}