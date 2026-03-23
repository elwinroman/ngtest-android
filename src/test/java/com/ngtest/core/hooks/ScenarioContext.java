package com.ngtest.core.hooks;

public class ScenarioContext {

    private int solicitudId;
    private int usuarioId;
    private String perfil;
    private int agenciaId;
    private String formularioAprobacion;
    private boolean runningE2E;
    private String moneda;
    private String monto;
    private String tipoCredito;
    private String documentoId;

    public int getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(int solicitudId) {
        this.solicitudId = solicitudId;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }

    public int getAgenciaId() {
        return agenciaId;
    }

    public void setAgenciaId(int agenciaId) {
        this.agenciaId = agenciaId;
    }

    public String getFormularioAprobacion() {
        return formularioAprobacion;
    }

    public void setFormularioAprobacion(String formularioAprobacion) {
        this.formularioAprobacion = formularioAprobacion;
    }

    public boolean isRunningE2E() {
        return runningE2E;
    }

    public void setRunningE2E(boolean runningE2E) {
        this.runningE2E = runningE2E;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    public String getMonto() {
        return monto;
    }

    public void setMonto(String monto) {
        this.monto = monto;
    }

    public String getTipoCredito() {
        return tipoCredito;
    }

    public void setTipoCredito(String tipoCredito) {
        this.tipoCredito = tipoCredito;
    }

    public String getDocumentoId() {
        return documentoId;
    }

    public void setDocumentoId(String documentoId) {
        this.documentoId = documentoId;
    }

    public void reset() {
        this.solicitudId = 0;
        this.usuarioId = 0;
        this.perfil = null;
        this.agenciaId = 0;
        this.formularioAprobacion = null;
        this.runningE2E = false;
        this.moneda = null;
        this.monto = null;
        this.tipoCredito = null;
        this.documentoId = null;
    }
}
