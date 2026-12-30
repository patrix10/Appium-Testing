package com.appium.reporting;

import org.openqa.selenium.TakesScreenshot;

public interface DriverProvider {
    TakesScreenshot getDriver();
}