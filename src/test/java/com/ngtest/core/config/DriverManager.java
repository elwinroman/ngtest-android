package com.ngtest.core.config;

import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DriverManager {

    private static final Logger logger = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<AndroidDriver> driverThread = new ThreadLocal<>();

    private DriverManager() {}

    public static AndroidDriver getDriver() {
        return driverThread.get();
    }

    public static void initDriver() {
        if (driverThread.get() != null) {
            logger.warn("Driver ya inicializado en este thread. Se reutiliza el existente.");
            return;
        }

        logger.info("Inicializando AndroidDriver...");
        AndroidDriver driver =
                new AndroidDriver(AppiumConfig.getServerUrl(), AppiumConfig.buildCapabilities());
        driverThread.set(driver);
        logger.info("AndroidDriver inicializado correctamente.");
    }

    public static void quitDriver() {
        AndroidDriver driver = driverThread.get();
        if (driver != null) {
            logger.info("Cerrando AndroidDriver...");
            driver.quit();
            driverThread.remove();
        }
    }
}
