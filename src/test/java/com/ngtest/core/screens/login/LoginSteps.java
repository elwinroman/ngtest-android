package com.ngtest.core.screens.login;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class LoginSteps {

    private final LoginActions actions = new LoginActions();

    @Given("el usuario abre la aplicacion")
    public void elUsuarioAbreLaAplicacion() {
        // TODO: implementar apertura de app
    }

    @When("ingresa el usuario {string} y la contrasena {string}")
    public void ingresaCredenciales(String usuario, String contrasena) {
        actions.login(usuario, contrasena);
    }

    @And("presiona el boton ingresar")
    public void presionaElBotonIngresar() {
        // tap ya incluido en actions.login()
    }

    @Then("se muestra el dashboard")
    public void seMuestraElDashboard() {
        actions.validarDashboard();
    }
}
