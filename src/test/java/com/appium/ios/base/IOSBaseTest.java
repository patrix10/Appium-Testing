package com.appium.ios.base;

import com.appium.reporting.DriverProvider;
import com.appium.reporting.ExtentReportListener;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

@Listeners(ExtentReportListener.class)
public class IOSBaseTest implements DriverProvider {

    protected IOSDriver driver;
    private AppiumDriverLocalService service;

    @BeforeMethod
    public void setUp() throws MalformedURLException {
        IOSTestConfig config = IOSTestConfig.load();
        URL url;
        if (IOSTestConfig.isBlank(config.serverUrl())) {
            service = AppiumDriverLocalService.buildDefaultService();
            service.start();
            url = service.getUrl();
        } else {
            url = URI.create(config.serverUrl()).toURL();
        }
        driver = new IOSDriver(url, config.createOptions());
    }

    @Override
    public IOSDriver getDriver() {
        return driver;
    }

    public void capturePageSource() throws IOException {
        Path path = Path.of("src", "test", "resources", "pageSources", "ios", "LoginPage.xml");
        Files.createDirectories(path.getParent());
        Files.writeString(path, driver.getPageSource());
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