package com.ngtest.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EnvironmentConfig {
    private static final Logger logger = LogManager.getLogger(EnvironmentConfig.class);
    private static EnvironmentConfig instance;
    private final Properties properties;

    private EnvironmentConfig() {
        properties = new Properties();
        String envName = System.getProperty("env", "qa");
        String fileName = "config/" + envName + ".properties";

        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input != null) {
                properties.load(input);
                logger.info("Configuración cargada: {}", fileName);
            } else {
                logger.warn(
                        "Archivo de configuración no encontrado: {}. Usando defaults.", fileName);
            }
        } catch (IOException e) {
            logger.error("Error cargando configuración: {}", e.getMessage());
        }
    }

    public static synchronized EnvironmentConfig getInstance() {
        if (instance == null) {
            instance = new EnvironmentConfig();
        }
        return instance;
    }

    public String get(String key) {
        return System.getProperty(key, properties.getProperty(key));
    }

    public String get(String key, String defaultValue) {
        String value = get(key);
        return value != null ? value : defaultValue;
    }

    public int getInt(String key, int defaultValue) {
        String value = get(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // --- Accessors de configuración ---

    public String getAppiumServerUrl() {
        return get("appium.server.url", "http://127.0.0.1:4723");
    }

    public String getDeviceName() {
        return get("device.name", "emulator-5554");
    }

    public String getAppPath() {
        return get("app.path", "apps/app-clientes.apk");
    }

    public String getAppPackage() {
        return get("app.package", "");
    }

    public String getAppActivity() {
        return get("app.activity", "");
    }

    public boolean isNoReset() {
        return Boolean.parseBoolean(get("app.noReset", "false"));
    }

    // --- Database ---

    public String getDbUrl() {
        return get("db.url", "");
    }

    public String getDbUser() {
        return get("db.user", "");
    }

    public String getDbPassword() {
        return get("db.password", "");
    }
}
