package com.appium.reporting;


import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriverException;
import org.testng.IConfigurationListener;
import org.testng.IExecutionListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ExtentReportListener implements ITestListener, IConfigurationListener, IExecutionListener {
    private static final Logger LOGGER = Logger.getLogger(ExtentReportListener.class.getName());
    private static final Path REPORT_DIRECTORY = Path.of(
            System.getProperty("appium.report.directory", Path.of("src", "reports").toString()));
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();
    private static ExtentReports reports;

    @Override
    public void onExecutionStart() {
        reports = new ExtentReports();
        reports.attachReporter(new ExtentSparkReporter(REPORT_DIRECTORY.resolve("index.html").toString()));
    }

    @Override
    public void onTestStart(ITestResult result) {
        CURRENT_TEST.set(reports.createTest(result.getMethod().getMethodName()));
    }

    public static void logStep(String message) {
        LOGGER.info(message);
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.info(message);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        CURRENT_TEST.get().pass("Test passed");
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        recordFailure(result, CURRENT_TEST.get());
        CURRENT_TEST.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = CURRENT_TEST.get();
        if (test == null) {
            test = reports.createTest(result.getMethod().getMethodName());
        }
        test.skip(result.getThrowable() == null ? "Test skipped" : result.getThrowable().toString());
        CURRENT_TEST.remove();
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {
        ExtentTest test = reports.createTest("Configuration: " + result.getMethod().getMethodName());
        recordFailure(result, test);
    }

    private void recordFailure(ITestResult result, ExtentTest test) {
        test.fail(result.getThrowable());
        if (!(result.getInstance() instanceof DriverProvider)) {
            return;
        }
        TakesScreenshot driver = ((DriverProvider) result.getInstance()).getDriver();
        if (driver == null) {
            test.warning("Screenshot unavailable: no driver session was created.");
            return;
        }
        try {
            Path screenshotDirectory = REPORT_DIRECTORY.resolve("screenshots");
            Files.createDirectories(screenshotDirectory);
            String filename = UUID.randomUUID() + ".png";
            Files.copy(driver.getScreenshotAs(OutputType.FILE).toPath(),
                    screenshotDirectory.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            test.addScreenCaptureFromPath("screenshots/" + filename);
        } catch (IOException | WebDriverException e) {
            LOGGER.log(Level.WARNING, "Could not capture or attach the failure screenshot", e);
            test.warning("Could not capture or attach the failure screenshot: " + e.getMessage());
        }
    }

    @Override
    public void onExecutionFinish() {
        reports.flush();
    }
}
