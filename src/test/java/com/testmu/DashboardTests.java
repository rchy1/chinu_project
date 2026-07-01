package com.testmu;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class DashboardTests {
    private WebDriver driver;

    @BeforeMethod
    public void setup() {
        driver = DriverFactory.createDriver();
        driver.get("http://localhost:4173/dashboard");
    }

    @AfterMethod
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void dashboardPageLoadsTitle() {
        Assert.assertTrue(driver.findElement(By.cssSelector("h1[data-test-id='dashboard-title']")).getText().contains("Dashboard"));
    }
}
