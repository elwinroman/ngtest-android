package com.ngtest.core.screens.login;

import static org.assertj.core.api.Assertions.assertThat;

import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LoginActions {

    private static final Logger logger = LogManager.getLogger(LoginActions.class);
    private final LoginScreen screen;

    public LoginActions() {
        this.screen = new LoginScreen();
    }

    @Step("Realizar login con usuario {usuario}")
    public void login(String usuario, String contrasena) {
        logger.info("Iniciando login con usuario: {}", usuario);
        screen.setUsuario(usuario);
        screen.setContrasena(contrasena);
        screen.tapBtnIngresar();
    }

    @Step("Validar que el dashboard sea visible")
    public void validarDashboard() {
        assertThat(screen.isDashboardVisible())
                .as("El dashboard debe ser visible después del login")
                .isTrue();
        logger.info("Dashboard cargado exitosamente.");
    }
}
