package com.ngtest.core.screens.login;

import com.ngtest.core.hooks.TestHooks;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Epic("App Clientes")
@Feature("Login")
public class LoginTest extends TestHooks {

    // TODO: Reemplazar credenciales hardcodeadas con DataProvider o config
    private static final String USUARIO = "usuario.prueba";
    private static final String PASSWORD = "456789";

    @Test(groups = {"smoke", "login"})
    @Story("Login exitoso con credenciales válidas")
    public void loginExitoso() {
        LoginActions login = new LoginActions();
        login.login(USUARIO, PASSWORD);
        login.validarDashboard();
    }
}
