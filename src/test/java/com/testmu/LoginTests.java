package com.testmu;

import com.testmu.llm.FailureExplainer;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

public class LoginTests {
    private WebDriver driver;
    private final FailureExplainer explainer = new FailureExplainer();

    @BeforeMethod
    public void setup() {
        driver = DriverFactory.createDriver();
        driver.get("http://localhost:4173/login");
    }

    @AfterMethod
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void validLoginShowsToken() {
        driver.findElement(By.id("email")).sendKeys("alice@example.com");
        driver.findElement(By.id("password")).sendKeys("Password123!");
        driver.findElement(By.id("submit")).click();
        Assert.assertTrue(driver.getPageSource().contains("token"));
    }

    @Test
    public void invalidLoginShowsError() {
        driver.findElement(By.id("email")).sendKeys("alice@example.com");
        driver.findElement(By.id("password")).sendKeys("wrong");
        driver.findElement(By.id("submit")).click();
        Assert.assertTrue(driver.getPageSource().contains("Invalid credentials"));
    }

    @Test
    public void failureExplainerRunsOnFailure() throws IOException {
        driver.findElement(By.id("email")).sendKeys("alice@example.com");
        driver.findElement(By.id("password")).sendKeys("wrong");
        driver.findElement(By.id("submit")).click();
        String explanation = explainer.explain("Simulated login failure from Selenium test");
        System.out.println("LLM explanation: " + explanation);
        Assert.assertTrue(explanation.contains("failure") || explanation.contains("Context"));
    }
}
