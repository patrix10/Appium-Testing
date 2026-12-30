package com.appium.ios.tests;

import com.appium.ios.base.IOSBaseTest;
import com.appium.ios.pages.IOSCartPage;
import com.appium.ios.pages.IOSCartPage.CartItem;
import com.appium.ios.pages.IOSCatalogPage;
import com.appium.ios.pages.IOSCheckoutPage;
import com.appium.ios.pages.IOSLoginPage;
import com.appium.ios.pages.IOSMenuPage;
import com.appium.ios.pages.IOSProductOverviewPage;
import com.appium.reporting.ExtentReportListener;
import com.appium.tests.EndToEndFlowTest;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Collectors;

public class IOSEndToEndFlowTest extends IOSBaseTest {
    private static final String FIRST_PRODUCT = "Sauce Labs Backpack - Black";
    private static final String SECOND_PRODUCT = "Sauce Labs Backpack - Violet";

    @Test
    public void loginThenShopAndProceedToCheckout() throws IOException {
        Properties credentials = loadCredentials();
        String username = requiredProperty(credentials, "username");
        String password = requiredProperty(credentials, "password");
        IOSCatalogPage catalog = new IOSCatalogPage(driver);
        IOSMenuPage menu = new IOSMenuPage(driver);
        IOSLoginPage login = new IOSLoginPage(driver);
        IOSProductOverviewPage productOverview = new IOSProductOverviewPage(driver);
        IOSCartPage cart = new IOSCartPage(driver);
        IOSCheckoutPage checkout = new IOSCheckoutPage(driver);

        ExtentReportListener.logStep("Verifying the product catalog");
        Assert.assertTrue(catalog.isDisplayed(), "Product catalog should be displayed");

        catalog.openMenu();
        Assert.assertTrue(menu.isLoginOptionDisplayed(), "Login option should be visible in the main menu");
        menu.openLogin();
        Assert.assertTrue(login.isDisplayed(), "Login page should be displayed from the main menu");
        capturePageSource();
        login.enterUsername(username);
        Assert.assertEquals(login.getUsername(), username, "Username should be entered");
        login.enterPassword(password);
        Assert.assertTrue(login.isPasswordEntered(), "Password should be entered");
        ExtentReportListener.logStep("Entered main menu login credentials");
        login.submit();
        Assert.assertTrue(login.waitUntilClosed(), "Successful login should leave the login page");
        Assert.assertTrue(catalog.isDisplayed(), "Product catalog should be displayed after login");
        ExtentReportListener.logStep("Logged in from the main menu");

        catalog.openProduct(FIRST_PRODUCT);
        Assert.assertTrue(productOverview.isDisplayed(), "First product overview should be displayed");
        Assert.assertEquals(productOverview.getQuantity(), 1, "First product quantity should default to one");
        productOverview.addToCart();
        Assert.assertEquals(productOverview.getCartCount(), 1, "One first product should be in the cart");
        ExtentReportListener.logStep("Added one " + FIRST_PRODUCT + " to the cart");

        productOverview.returnToCatalog();
        Assert.assertTrue(catalog.isDisplayed(), "Product catalog should be displayed after returning");
        catalog.openProduct(SECOND_PRODUCT);
        Assert.assertTrue(productOverview.isDisplayed(), "Violet product overview should be displayed");
        productOverview.setQuantity(2);
        Assert.assertEquals(productOverview.getQuantity(), 2, "Violet product quantity should be two");
        productOverview.addToCart();
        Assert.assertEquals(productOverview.getCartCount(), 3, "The cart should contain three items");
        ExtentReportListener.logStep("Added two " + SECOND_PRODUCT + " items to the cart");

        productOverview.openCart();
        Assert.assertTrue(cart.isDisplayed(), "Cart page should be displayed");
        var cartItems = cart.getItems();
        Map<String, Integer> expectedQuantities = Map.of(FIRST_PRODUCT, 1, SECOND_PRODUCT, 2);
        Set<String> cartProductNames = cartItems.stream()
                .map(CartItem::productName)
                .collect(Collectors.toSet());
        Assert.assertEquals(cartProductNames, expectedQuantities.keySet(),
                "Cart should contain the first product and the violet product");
        Assert.assertEquals(cartItems.size(), 2, "Cart should contain two distinct products");
        Assert.assertTrue(cartItems.stream().allMatch(item -> item.unitPrice().equals(new BigDecimal("29.99"))),
                "Both products should have a unit price of $29.99");
        Assert.assertEquals(cart.getItemCountText(), "3 Items", "Cart item count should match quantities");

        BigDecimal calculatedTotal = cartItems.stream()
                .map(item -> item.unitPrice().multiply(BigDecimal.valueOf(expectedQuantities.get(item.productName()))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Assert.assertEquals(calculatedTotal, new BigDecimal("89.97"), "Calculated cart total should be $89.97");
        Assert.assertTrue(cart.isTotalPriceDisplayed("$89.97"), "Displayed cart total should match the calculated total");
        ExtentReportListener.logStep("Verified cart quantities and the $89.97 total");

        cart.proceedToCheckout();
        Assert.assertTrue(cart.waitUntilClosed(), "Checkout should open after proceeding from the cart");
        Assert.assertTrue(checkout.isShippingStepDisplayed(), "Checkout shipping step should be displayed");
        checkout.enterShippingDetails(
                "Pratik Vedansh Singh",
                "14 Parmeshwar park society N.R Suryam Greens",
                "Vastral RTO Ahmedabad",
                "Ahmedabad",
                "Gujarat",
                "382418",
                "India");
        ExtentReportListener.logStep("Entered shipping details");
        checkout.continueToPayment();
        Assert.assertTrue(checkout.isPaymentStepDisplayed(), "Checkout payment step should be displayed");
        checkout.enterPaymentDetails("Pratik Vedansh Singh", "11111111111111", "11/27", "123");
        ExtentReportListener.logStep("Entered payment details");
        checkout.reviewOrder();
        Assert.assertTrue(checkout.isReviewDisplayed(), "Order review should be displayed");
        Assert.assertEquals(checkout.getItemCountText(), "3item", "Review item count should match cart quantities");

        ExtentReportListener.logStep("Verified the 3-item checkout count");

        checkout.placeOrder();
        Assert.assertTrue(checkout.isCheckoutCompleteDisplayed(), "Checkout completion page should be displayed");
        Assert.assertEquals(checkout.getThankYouMessage(), "Thank you for your order. Your order has been dispatched and will arrive as soon as possible!",
                "Checkout completion should show the thank-you message");
        ExtentReportListener.logStep("Verified the checkout completion confirmation");
        checkout.continueShopping();
        Assert.assertTrue(catalog.isDisplayed(), "Catalog should be displayed after continuing shopping");
    }

    private static Properties loadCredentials() {
        return EndToEndFlowTest.loadCredentials(System::getenv,
                () -> IOSEndToEndFlowTest.class.getClassLoader().getResourceAsStream("config.properties"));
    }

    private static String requiredProperty(Properties properties, String name) {
        String value = properties.getProperty(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Set the '" + name + "' property in src/test/resources/config.properties");
        }
        return value.trim();
    }
}