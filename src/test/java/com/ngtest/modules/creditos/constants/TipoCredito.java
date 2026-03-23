package com.ngtest.modules.creditos.constants;

public enum TipoCredito {
    PYME("PYME"),
    CONSUMO("Consumo"),
    AGRICOLA("Agrícola"),
    RURAL("Rural"),
    PERSONAL("Personal"),
    CONVENIO("Convenio");

    private final String descripcion;

    TipoCredito(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
