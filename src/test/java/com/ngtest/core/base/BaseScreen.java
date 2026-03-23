package com.ngtest.core.base;

import com.ngtest.core.config.DriverManager;
import com.ngtest.core.constants.Timeout;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.Collections;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BaseScreen {

    protected final Logger logger = LogManager.getLogger(getClass());

    protected AndroidDriver driver() {
        return DriverManager.getDriver();
    }

    // --- Esperas explícitas ---

    protected WebElement waitForVisible(By locator) {
        return waitForVisible(locator, Timeout.DEFAULT);
    }

    protected WebElement waitForVisible(By locator, int timeoutSeconds) {
        return new WebDriverWait(driver(), Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return waitForClickable(locator, Timeout.DEFAULT);
    }

    protected WebElement waitForClickable(By locator, int timeoutSeconds) {
        return new WebDriverWait(driver(), Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean waitForGone(By locator, int timeoutSeconds) {
        return new WebDriverWait(driver(), Duration.ofSeconds(timeoutSeconds))
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected boolean isElementPresent(By locator) {
        try {
            driver().findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // --- Interacciones elementales ---

    protected void tap(By locator) {
        waitForClickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    protected void tapWithRetry(By locator, int maxRetries) {
        for (int i = 0; i < maxRetries; i++) {
            try {
                waitForClickable(locator, Timeout.SHORT).click();
                return;
            } catch (Exception e) {
                logger.warn("Reintento {}/{} tap en {}", i + 1, maxRetries, locator);
                if (i == maxRetries - 1) throw e;
            }
        }
    }

    // --- Gestos mobile ---

    protected void swipeUp() {
        swipe(0.8, 0.2);
    }

    protected void swipeDown() {
        swipe(0.2, 0.8);
    }

    private void swipe(double startPercent, double endPercent) {
        Dimension size = driver().manage().window().getSize();
        int centerX = size.width / 2;
        int startY = (int) (size.height * startPercent);
        int endY = (int) (size.height * endPercent);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(
                finger.createPointerMove(
                        Duration.ZERO, PointerInput.Origin.viewport(), centerX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(
                finger.createPointerMove(
                        Duration.ofMillis(600), PointerInput.Origin.viewport(), centerX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver().perform(Collections.singletonList(swipe));
    }

    protected void scrollToElement(By locator, int maxSwipes) {
        for (int i = 0; i < maxSwipes; i++) {
            if (isElementPresent(locator)) return;
            swipeUp();
        }
        logger.warn("Elemento {} no encontrado después de {} swipes", locator, maxSwipes);
    }
}
