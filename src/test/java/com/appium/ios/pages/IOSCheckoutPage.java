package com.appium.ios.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;

public class IOSCheckoutPage extends IOSBasePage {
    private final By itemCount = AppiumBy.iOSNsPredicateString(
            "type == 'XCUIElementTypeStaticText' AND label ENDSWITH 'item'");
    private final By thankYouMessage = AppiumBy.iOSNsPredicateString(
            "type == 'XCUIElementTypeStaticText' AND label BEGINSWITH 'Thank you for your order'");

    public IOSCheckoutPage(IOSDriver driver) {
        super(driver);
    }

    public boolean isShippingStepDisplayed() {
        return visible(text("Enter a shipping address")).isDisplayed();
    }

    public void enterShippingDetails(String fullName, String addressLine1, String addressLine2,
                                     String city, String state, String zipCode, String country) {
        // The fields have no identifiers, so they are located by placeholder. Order follows the screen.
        replaceText(field("Rebecca Winter"), fullName);
        replaceText(field("Mandorley 112"), addressLine1);
        replaceText(field("Entrance 1"), addressLine2);
        replaceText(field("Truro"), city);
        replaceText(field("89750"), zipCode);
        replaceText(field("Cornwall"), state);
        replaceText(field("United Kingdom"), country);
    }

    public void continueToPayment() {
        scrollTo(button("To Payment")).click();
    }

    public boolean isPaymentStepDisplayed() {
        return visible(text("Enter a payment method")).isDisplayed();
    }

    public void enterPaymentDetails(String fullName, String cardNumber, String expirationDate, String securityCode) {
        replaceText(field("Maxim Winter"), fullName);
        replaceText(field("3258 1265 7568 7896"), cardNumber);
        // The app inserts the slash itself.
        replaceText(field("03/25"), expirationDate.replace("/", ""));
        replaceText(field("123"), securityCode);
    }

    public void reviewOrder() {
        scrollTo(button("Review Order")).click();
    }

    public boolean isReviewDisplayed() {
        return visible(text("Review your order")).isDisplayed();
    }

    public String getItemCountText() {
        return scrollTo(itemCount).getText();
    }

    public void placeOrder() {
        scrollTo(button("Place Order")).click();
    }

    public boolean isCheckoutCompleteDisplayed() {
        return present(id("CheckoutComplete-screen"));
    }

    public String getThankYouMessage() {
        return visible(thankYouMessage).getText();
    }

    public void continueShopping() {
        tap(id("ContinueShopping"));
    }

    private static By field(String placeholder) {
        return AppiumBy.iOSNsPredicateString(
                "type == 'XCUIElementTypeTextField' AND placeholderValue == '" + placeholder + "'");
    }
}