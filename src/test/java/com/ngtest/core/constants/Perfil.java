package com.ngtest.core.constants;

public enum Perfil {
    ASESOR_NEGOCIOS("Asesor de Negocios"),
    JEFE_OFICINA("Jefe de Oficina"),
    ADMINISTRADOR("Administrador");

    private final String descripcion;

    Perfil(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
