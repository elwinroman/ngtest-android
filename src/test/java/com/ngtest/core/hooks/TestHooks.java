package com.ngtest.core.hooks;

import com.ngtest.core.config.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class TestHooks {

    private static final Logger logger = LogManager.getLogger(TestHooks.class);
    protected final ScenarioContext context = new ScenarioContext();

    @BeforeMethod
    public void setUp() {
        logger.info("=== Iniciando test ===");
        DriverManager.initDriver();
        context.reset();
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            logger.error("Test FALLIDO: {}", result.getName());
            takeScreenshot("fallo_" + result.getName());
        }
        DriverManager.quitDriver();
        logger.info("=== Test finalizado ===");
    }

    private void takeScreenshot(String name) {
        AndroidDriver driver = DriverManager.getDriver();
        if (driver == null) return;

        try {
            byte[] screenshot = driver.getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(screenshot), "png");
        } catch (Exception e) {
            logger.warn("No se pudo capturar screenshot: {}", e.getMessage());
        }
    }
}
