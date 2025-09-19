package com.selenium.AutomationExercise;

import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.ByteArrayInputStream;
import java.time.Duration;

public class BaseTest {
    protected WebDriver driver;

    @BeforeClass
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    // Manual screenshot call (use this inside your test steps)
    public void takeScreenshot(String stepName) {
        if (driver != null) {
            try {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment(stepName, new ByteArrayInputStream(screenshot));
            } catch (Exception e) {
                System.out.println("⚠️ Could not capture screenshot: " + e.getMessage());
            }
        }
    }

    // Auto screenshot ONLY on failure
    @AfterMethod(alwaysRun = true)
    public void captureScreenshot(ITestResult result) {
        if (driver == null) return;

        if (result.getStatus() == ITestResult.FAILURE) {
            takeScreenshot("❌ Failed Test: " + result.getMethod().getMethodName());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
