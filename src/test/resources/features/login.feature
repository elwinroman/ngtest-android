@login
Feature: : Login
  Como usuario quiero ingresar mis credenciales
  para acceder a la app y visualizar el dashboard.

  @smoke
  Scenario Outline: Login exitoso
    Given el usuario abre la aplicacion
    When ingresa el usuario "<usuario>" y la contrasena "<password>"
    And presiona el boton ingresar
    Then se muestra el dashboard

    Examples:
      | usuario        | password |
      | usuario.prueba | 456789   |
