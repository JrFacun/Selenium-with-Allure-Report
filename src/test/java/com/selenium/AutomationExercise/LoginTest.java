package com.selenium.AutomationExercise;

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

@Epic("Automation Exercise")
@Feature("User Login")
public class LoginTest extends BaseTest {

    private WebDriverWait wait;

    @Test(dependsOnGroups = {"registration"}, description = "Positive: login with the account created by registration")
    @Severity(SeverityLevel.NORMAL)
    public void testUserLogin() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        Assert.assertNotNull(TestData.registeredEmail, "No registered email found — ensure registration ran first");
        Assert.assertNotNull(TestData.registeredPassword, "No registered password found — ensure registration ran first");

        driver.get("https://automationexercise.com/login");
        takeScreenshot("Login page opened");
        Allure.step("Opening login page for: " + TestData.registeredEmail);

        // Verify login page UI elements
        Assert.assertTrue(driver.findElement(By.xpath("//input[@data-qa='login-email']")).isDisplayed(), "Login email field missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//input[@data-qa='login-password']")).isDisplayed(), "Login password field missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//button[text()='Login']")).isDisplayed(), "Login button missing!");
        takeScreenshot("Login page UI verified");

        driver.findElement(By.xpath("//input[@data-qa='login-email']")).sendKeys(TestData.registeredEmail);
        driver.findElement(By.xpath("//input[@data-qa='login-password']")).sendKeys(TestData.registeredPassword);
        takeScreenshot("Entered login credentials");
        driver.findElement(By.xpath("//button[text()='Login']")).click();

        WebElement logout = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//a[contains(text(),'Logout')]")
        ));
        Assert.assertTrue(logout.isDisplayed(), "Logout link not present — login probably failed");
        Allure.step("Login successful for: " + TestData.registeredEmail);
        takeScreenshot("Login success page");

        try {
            logout.click();
            takeScreenshot("User logged out after login test");
        } catch (Exception ignored) {}
    }

    @Test(description = "Negative: Login with wrong password should fail", dependsOnGroups = {"registration"})
    public void testLoginWithWrongPassword() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.get("https://automationexercise.com/login");
        takeScreenshot("Login page opened for negative test");

        driver.findElement(By.xpath("//input[@data-qa='login-email']")).sendKeys(TestData.registeredEmail);
        driver.findElement(By.xpath("//input[@data-qa='login-password']")).sendKeys("WrongPassword123");
        driver.findElement(By.xpath("//button[text()='Login']")).click();

        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Your email or password is incorrect!')]")
        ));
        Assert.assertTrue(error.isDisplayed(), "Expected login failure message not shown");
        Allure.step("Error message displayed for wrong password attempt");
        takeScreenshot("Login failure with wrong password");
    }

    @Test(description = "UI Check: Verify login page contains all key fields")
    public void testLoginPageUIElements() {
        driver.get("https://automationexercise.com/login");

        // Check key login page UI elements
        Assert.assertTrue(driver.findElement(By.xpath("//input[@data-qa='login-email']")).isDisplayed(), "Login email field missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//input[@data-qa='login-password']")).isDisplayed(), "Login password field missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//button[text()='Login']")).isDisplayed(), "Login button missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//input[@data-qa='signup-email']")).isDisplayed(), "Signup email field missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//button[text()='Signup']")).isDisplayed(), "Signup button missing!");

        takeScreenshot("Login/Signup page UI verified");
        Allure.step("All key login & signup elements are present on the page");
    }
}
        