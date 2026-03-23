package com.ngtest.core.utils;

import com.ngtest.core.config.DriverManager;
import com.ngtest.core.constants.Timeout;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class AlertUtil {

    private static final Logger logger = LogManager.getLogger(AlertUtil.class);

    private AlertUtil() {
        // asdasd
    }

    public static boolean procesarAlerta(By dialogoLocator, By botonLocator) {
        return procesarAlerta(dialogoLocator, botonLocator, Timeout.DEFAULT, false);
    }

    public static boolean procesarAlerta(
            By dialogoLocator, By botonLocator, int timeoutSeconds, boolean esOpcional) {
        AndroidDriver driver = DriverManager.getDriver();
        try {
            WebElement dialogo =
                    new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                            .until(ExpectedConditions.visibilityOfElementLocated(dialogoLocator));

            String texto = dialogo.getText();
            logger.info("Alerta detectada: {}", texto);

            WebElement boton = driver.findElement(botonLocator);
            boton.click();
            logger.info("Alerta procesada correctamente.");
            return true;

        } catch (Exception e) {
            if (esOpcional) {
                logger.debug("Alerta opcional no detectada en {}s", timeoutSeconds);
            } else {
                logger.error("Alerta no detectada en {}s: {}", timeoutSeconds, e.getMessage());
            }
            return false;
        }
    }

    public static boolean existeAlerta(By dialogoLocator, int timeoutSeconds) {
        try {
            new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(timeoutSeconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(dialogoLocator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
