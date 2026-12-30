package com.appium.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

public class CartPage {
    private static final String APP_ID = "com.saucelabs.mydemoapp.android";
    private final WebDriverWait wait;
    private final By pageTitle = By.xpath("//android.widget.TextView[@resource-id='"
            + APP_ID + ":id/productTV' and @text='My Cart']");
    private final By cartRows = By.xpath("//androidx.recyclerview.widget.RecyclerView[@resource-id='"
            + APP_ID + ":id/productRV']/android.view.ViewGroup");
    private final By itemCount = By.id(APP_ID + ":id/itemsTV");
    private final By totalPrice = By.id(APP_ID + ":id/totalPriceTV");
    private final By checkoutButton = By.xpath("//android.widget.Button[@resource-id='"
            + APP_ID + ":id/cartBt' and @text='Proceed To Checkout']");

    public CartPage(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(pageTitle)).isDisplayed();
    }

    public List<CartItem> getItems() {
        List<WebElement> rows = wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(cartRows));
        return rows.stream().map(row -> new CartItem(
                row.findElement(By.id(APP_ID + ":id/titleTV")).getText(),
                parsePrice(row.findElement(By.id(APP_ID + ":id/priceTV")).getText())
        )).toList();
    }

    public String getItemCountText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(itemCount)).getText();
    }

    public String getTotalPriceText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(totalPrice)).getText();
    }

    public void proceedToCheckout() {
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton)).click();
    }

    public boolean waitUntilClosed() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(pageTitle));
    }

    private static BigDecimal parsePrice(String price) {
        return new BigDecimal(price.replace("$", "").trim());
    }

    public record CartItem(String productName, BigDecimal unitPrice) {
    }
}
