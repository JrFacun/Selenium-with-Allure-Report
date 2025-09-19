package com.selenium.AutomationExercise;

/**
 * Simple container for test data shared between tests.
 * Using a dedicated holder is cleaner than referencing test classes directly.
 */
public class TestData {
    public static volatile String registeredEmail;
    public static volatile String registeredPassword;
}
