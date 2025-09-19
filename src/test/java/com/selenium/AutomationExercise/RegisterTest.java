package com.selenium.AutomationExercise;

import com.github.javafaker.Faker;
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
import java.util.UUID;

@Epic("Automation Exercise")
@Feature("User Registration")
public class RegisterTest extends BaseTest {

    private WebDriverWait wait;

    @Test(groups = {"registration"}, description = "Positive: Register new user (creates credentials for login)")
    @Severity(SeverityLevel.BLOCKER)
    public void testPositiveRegistration() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        Faker faker = new Faker();

        String email = "testuser_" + UUID.randomUUID().toString().substring(0, 8) + "@mail.com";
        String password = "Password123";

        TestData.registeredEmail = email;
        TestData.registeredPassword = password;

        driver.get("https://automationexercise.com/login");
        takeScreenshot("Opened registration page");

        // Assert UI elements before interacting
        Assert.assertTrue(driver.findElement(By.name("name")).isDisplayed(), "Name field is missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//input[@data-qa='signup-email']")).isDisplayed(), "Signup email field is missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//button[text()='Signup']")).isDisplayed(), "Signup button is missing!");
        Allure.step("Verified registration UI elements are present");

        wait.until(ExpectedConditions.elementToBeClickable(By.name("name"))).sendKeys(faker.name().firstName());
        driver.findElement(By.xpath("//input[@data-qa='signup-email']")).sendKeys(email);
        takeScreenshot("Signup details filled");

        driver.findElement(By.xpath("//button[text()='Signup']")).click();

        wait.until(ExpectedConditions.elementToBeClickable(By.id("id_gender1"))).click();
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("days")).sendKeys("1");
        driver.findElement(By.id("months")).sendKeys("January");
        driver.findElement(By.id("years")).sendKeys("1990");

        driver.findElement(By.id("first_name")).sendKeys(faker.name().firstName());
        driver.findElement(By.id("last_name")).sendKeys(faker.name().lastName());
        driver.findElement(By.id("address1")).sendKeys(faker.address().streetAddress());
        driver.findElement(By.id("state")).sendKeys("State");
        driver.findElement(By.id("city")).sendKeys("City");
        driver.findElement(By.id("zipcode")).sendKeys("12345");
        driver.findElement(By.id("mobile_number")).sendKeys("09123456789");
        takeScreenshot("Registration form completed");

        driver.findElement(By.xpath("//button[text()='Create Account']")).click();

        WebElement accountCreatedMsg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(),'Account Created!')]"))
        );
        Assert.assertTrue(accountCreatedMsg.isDisplayed(), "Account Created message was not displayed");
        Allure.step("Account Created for: " + email);
        takeScreenshot("Account created success page");

        try {
            WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Continue']")));
            Assert.assertTrue(continueBtn.isDisplayed(), "Continue button missing after account creation");
            continueBtn.click();
        } catch (Exception ignored) {}

        try {
            if (driver.findElements(By.xpath("//a[contains(text(),'Logout')]")).size() > 0) {
                driver.findElement(By.xpath("//a[contains(text(),'Logout')]")).click();
                takeScreenshot("User logged out after registration");
            }
        } catch (Exception ignored) {}

        Allure.step("Registration finished and TestData populated");
    }

    @Test(description = "Negative: Reusing same email should show existing-email error", dependsOnGroups = {"registration"})
    public void testRegisterWithExistingEmail() {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        String emailToUse = (TestData.registeredEmail != null) ? TestData.registeredEmail : "fallback@mail.com";

        driver.get("https://automationexercise.com/login");

        // Assert presence of signup form fields
        Assert.assertTrue(driver.findElement(By.name("name")).isDisplayed(), "Name field is missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//input[@data-qa='signup-email']")).isDisplayed(), "Signup email field is missing!");
        takeScreenshot("Checked signup form UI before negative test");

        wait.until(ExpectedConditions.elementToBeClickable(By.name("name"))).sendKeys("SomeName");
        driver.findElement(By.xpath("//input[@data-qa='signup-email']")).sendKeys(emailToUse);
        driver.findElement(By.xpath("//button[text()='Signup']")).click();

        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Email Address already exist')]")
        ));
        Assert.assertTrue(error.isDisplayed(), "Expected existing-email error not shown");
        Allure.step("Existing-email validation shown for: " + emailToUse);
        takeScreenshot("Existing email error message");
    }

    @Test(description = "UI Check: Verify registration page contains all key fields")
    public void testRegistrationPageUIElements() {
        driver.get("https://automationexercise.com/login");

        // Assert presence of critical fields
        Assert.assertTrue(driver.findElement(By.name("name")).isDisplayed(), "Name field missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//input[@data-qa='signup-email']")).isDisplayed(), "Email field missing!");
        Assert.assertTrue(driver.findElement(By.xpath("//button[text()='Signup']")).isDisplayed(), "Signup button missing!");
        takeScreenshot("Verified registration UI fields");

        Allure.step("All key elements on registration page are present");
    }
}
