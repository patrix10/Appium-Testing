package com.appium.ios.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.ios.IOSDriver;

public class IOSCatalogPage extends IOSBasePage {

    public IOSCatalogPage(IOSDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return present(id("Catalog-screen"));
    }

    public void openMenu() {
        tap(id("More-tab-item"));
    }

    public void openProduct(String productName) {
        scrollTo(AppiumBy.iOSNsPredicateString(
                "name == 'Product Name' AND label == '" + productName + "'")).click();
    }
}