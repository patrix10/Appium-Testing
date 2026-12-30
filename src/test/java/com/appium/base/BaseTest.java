package com.appium.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import com.appium.reporting.DriverProvider;
import com.appium.reporting.ExtentReportListener;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Listeners(ExtentReportListener.class)
public class BaseTest implements DriverProvider {

    protected AndroidDriver driver;
    private AppiumDriverLocalService service;

    @BeforeMethod
    public void setUp() {
        BaseTestConfig config = BaseTestConfig.load();
        UiAutomator2Options options = config.createOptions();

        service = new AppiumServiceBuilder()
                .withAppiumJS(new File(config.appiumJs()))
                .withIPAddress(config.serverIp())
                .usingPort(config.serverPort())
                .build();
        service.start();

        driver = new AndroidDriver(service.getUrl(), options);
    }

    public AndroidDriver getDriver() {
        return driver;
    }

    public void capturePageSource() throws IOException {
        Path pageSourcePath = Path.of("src", "test", "resources", "pageSources", "LoginPage.xml");
        Files.createDirectories(pageSourcePath.getParent());
        Files.writeString(pageSourcePath, driver.getPageSource());
        System.out.println("Page source saved to " + pageSourcePath.toAbsolutePath());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
                driver = null;
            }
        } finally {
            if (service != null && service.isRunning()) {
                service.stop();
            }
        }
    }
}
