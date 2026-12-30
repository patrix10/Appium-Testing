package com.appium.ios.pages;

import io.appium.java_client.ios.IOSDriver;

public class IOSMenuPage extends IOSBasePage {
    // The app uses this identifier for both Login and Log Out.
    private static final String LOGIN_ITEM = "LogOut-menu-item";

    public IOSMenuPage(IOSDriver driver) {
        super(driver);
    }

    public boolean isLoginOptionDisplayed() {
        return present(id(LOGIN_ITEM));
    }

    public void openLogin() {
        tap(id(LOGIN_ITEM));
    }
}