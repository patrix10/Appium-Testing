package com.appium.ios.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.math.BigDecimal;
import java.util.List;

public class IOSCartPage extends IOSBasePage {
    private final By screen = id("Cart-screen");
    private final By cartRows = By.className("XCUIElementTypeCell");
    private final By itemCount = AppiumBy.iOSNsPredicateString(
            "type == 'XCUIElementTypeStaticText' AND label ENDSWITH ' Items'");

    public IOSCartPage(IOSDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return present(screen);
    }

    public List<CartItem> getItems() {
        List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(cartRows));
        return rows.stream().map(row -> new CartItem(
                row.findElement(AppiumBy.iOSNsPredicateString("label BEGINSWITH 'Sauce Labs'")).getAttribute("label"),
                new BigDecimal(row.findElement(AppiumBy.iOSNsPredicateString("label BEGINSWITH '$'"))
                        .getAttribute("label").replace("$", "").trim())
        )).toList();
    }

    public String getItemCountText() {
        return visible(itemCount).getText();
    }

    public boolean isTotalPriceDisplayed(String price) {
        return visible(text(price)).isDisplayed();
    }

    public void proceedToCheckout() {
        tap(id("ProceedToCheckout"));
    }

    public boolean waitUntilClosed() {
        return gone(id("ProceedToCheckout"));
    }

    public record CartItem(String productName, BigDecimal unitPrice) {
    }
}