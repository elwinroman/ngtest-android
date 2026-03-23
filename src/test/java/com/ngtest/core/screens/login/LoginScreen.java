package com.ngtest.core.screens.login;

import com.ngtest.core.base.BaseScreen;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class LoginScreen extends BaseScreen {

    // --- Locators ---
    // TODO: Reemplazar con accessibilityId o resource-id reales de la APK
    private final By txtUsuario = By.id("com.app.clientes:id/txtUsuario");
    private final By txtContrasena = By.id("com.app.clientes:id/txtContrasena");
    private final By btnIngresar = By.id("com.app.clientes:id/btnIngresar");
    private final By lblDashboard = By.id("com.app.clientes:id/lblDashboard");

    // --- Interacciones elementales ---

    @Step("Ingresar usuario: {usuario}")
    public void setUsuario(String usuario) {
        type(txtUsuario, usuario);
    }

    @Step("Ingresar contraseña")
    public void setContrasena(String contrasena) {
        type(txtContrasena, contrasena);
    }

    @Step("Tap en botón Ingresar")
    public void tapBtnIngresar() {
        tap(btnIngresar);
    }

    public boolean isDashboardVisible() {
        try {
            waitForVisible(lblDashboard, 30);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
