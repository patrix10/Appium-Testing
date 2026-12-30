package com.appium.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CheckoutPage {
    private static final String APP_ID = "com.saucelabs.mydemoapp.android";
    private final WebDriverWait wait;
    private final By shippingPrompt = By.xpath("//android.widget.TextView[@resource-id='"
            + APP_ID + ":id/enterShippingAddressTV' and @text='Enter a shipping address']");
    private final By paymentPrompt = By.id(APP_ID + ":id/enterPaymentMethodTV");
    private final By reviewPrompt = By.xpath("//android.widget.TextView[@resource-id='"
            + APP_ID + ":id/enterShippingAddressTV' and @text='Review your order']");
    private final By paymentButton = By.id(APP_ID + ":id/paymentBtn");
    private final By completeTitle = By.id(APP_ID + ":id/completeTV");
    private final By thankYouMessage = By.id(APP_ID + ":id/thankYouTV");
    private final By continueShoppingButton = By.id(APP_ID + ":id/shoopingBt");
    private final By itemCount = By.id(APP_ID + ":id/itemNumberTV");
    private final By totalAmount = By.id(APP_ID + ":id/totalAmountTV");

    public CheckoutPage(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isShippingStepDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(shippingPrompt)).isDisplayed();
    }

    public void enterShippingDetails(String fullName, String addressLine1, String addressLine2,
                                     String city, String state, String zipCode, String country) {
        replaceText(By.id(APP_ID + ":id/fullNameET"), fullName);
        replaceText(By.id(APP_ID + ":id/address1ET"), addressLine1);
        replaceText(By.id(APP_ID + ":id/address2ET"), addressLine2);
        replaceText(By.id(APP_ID + ":id/cityET"), city);
        replaceText(By.id(APP_ID + ":id/stateET"), state);
        replaceText(By.id(APP_ID + ":id/zipET"), zipCode);
        replaceText(By.id(APP_ID + ":id/countryET"), country);
    }

    public void continueToPayment() {
        wait.until(ExpectedConditions.elementToBeClickable(paymentButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(paymentPrompt));
    }

    public boolean isPaymentStepDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(paymentPrompt)).isDisplayed();
    }

    public void enterPaymentDetails(String fullName, String cardNumber, String expirationDate, String securityCode) {
        replaceText(By.id(APP_ID + ":id/nameET"), fullName);
        replaceText(By.id(APP_ID + ":id/cardNumberET"), cardNumber);
        replaceText(By.id(APP_ID + ":id/expirationDateET"), expirationDate);
        replaceText(By.id(APP_ID + ":id/securityCodeET"), securityCode);
    }

    public void reviewOrder() {
        wait.until(ExpectedConditions.elementToBeClickable(paymentButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(reviewPrompt));
    }

    public boolean isReviewDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(reviewPrompt)).isDisplayed();
    }

    public String getItemCountText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(itemCount)).getText();
    }

    public String getTotalAmountText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(totalAmount)).getText();
    }

    public void placeOrder() {
        wait.until(ExpectedConditions.elementToBeClickable(paymentButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(completeTitle));
    }

    public boolean isCheckoutCompleteDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(completeTitle)).isDisplayed();
    }

    public String getThankYouMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(thankYouMessage)).getText();
    }

    public void continueShopping() {
        wait.until(ExpectedConditions.elementToBeClickable(continueShoppingButton)).click();
    }

    private void replaceText(By locator, String text) {
        var field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        field.clear();
        field.sendKeys(text);
    }
}
