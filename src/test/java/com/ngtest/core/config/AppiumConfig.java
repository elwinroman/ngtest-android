package com.ngtest.core.config;

import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;
import java.net.URL;

public class AppiumConfig {

    private AppiumConfig() {}

    public static UiAutomator2Options buildCapabilities() {
        UiAutomator2Options options = new UiAutomator2Options();
        EnvironmentConfig env = EnvironmentConfig.getInstance();

        options.setPlatformName("Android");
        options.setAutomationName("UiAutomator2");
        options.setDeviceName(env.getDeviceName());
        options.setApp(env.getAppPath());
        options.setNoReset(env.isNoReset());
        options.setNewCommandTimeout(java.time.Duration.ofSeconds(300));

        String appPackage = env.getAppPackage();
        if (appPackage != null && !appPackage.isEmpty()) {
            options.setAppPackage(appPackage);
        }

        String appActivity = env.getAppActivity();
        if (appActivity != null && !appActivity.isEmpty()) {
            options.setAppActivity(appActivity);
        }

        return options;
    }

    public static URL getServerUrl() {
        try {
            return new URL(EnvironmentConfig.getInstance().getAppiumServerUrl());
        } catch (MalformedURLException e) {
            throw new RuntimeException("URL de Appium server inválida: " + e.getMessage(), e);
        }
    }
}
