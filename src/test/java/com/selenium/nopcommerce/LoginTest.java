package com.selenium.nopcommerce;

import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

@Epic("NopCommerce Admin")
@Feature("Login Module")
public class LoginTest extends BaseTest {

    private WebDriverWait wait;

    @Test(description = "Positive: Admin can login with valid credentials")
    @Severity(SeverityLevel.BLOCKER)
    public void testValidLogin() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get("https://admin-demo.nopcommerce.com/admin/");
        takeScreenshot("Login page loaded");

        // Default demo credentials
        String email = "admin@yourstore.com";
        String password = "admin";

        WebElement emailInput = wait.until(ExpectedConditions.elementToBeClickable(By.id("Email")));
        emailInput.clear();
        emailInput.sendKeys(email);
        driver.findElement(By.id("Password")).clear();
        driver.findElement(By.id("Password")).sendKeys(password);
        takeScreenshot("Credentials entered");

        driver.findElement(By.cssSelector("button[type='submit']")).click();
        takeScreenshot("Clicked login button");

        // Assert dashboard visible
        WebElement dashboardTitle = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[contains(text(),'Dashboard')]"))
        );
        Assert.assertTrue(dashboardTitle.isDisplayed(), "Dashboard title should be visible after login");
        Allure.step("Successfully logged in with valid credentials");
        takeScreenshot("Dashboard page after login");
    }

    @Test(description = "Negative: Login with invalid password")
    @Severity(SeverityLevel.CRITICAL)
    public void testInvalidPassword() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get("https://admin-demo.nopcommerce.com/admin/");
        takeScreenshot("Login page loaded");

        String email = "admin@yourstore.com";
        String password = "wrongPassword";

        WebElement emailInput = wait.until(ExpectedConditions.elementToBeClickable(By.id("Email")));
        emailInput.clear();
        emailInput.sendKeys(email);
        driver.findElement(By.id("Password")).clear();
        driver.findElement(By.id("Password")).sendKeys(password);
        takeScreenshot("Invalid credentials entered");

        driver.findElement(By.cssSelector("button[type='submit']")).click();
        takeScreenshot("Clicked login button");

        // Assert error message appears
        WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".message-error.validation-summary-errors")
        ));
        Assert.assertTrue(errorMsg.isDisplayed(), "Error message should be displayed for invalid login");
        Allure.step("Error message shown for invalid credentials: " + errorMsg.getText());
        takeScreenshot("Error message displayed");
    }
}
