package com.ups.proyecto_seguros.model;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

public class Poliza {

    private Long id;
    private String numeroPoliza;
    private String tipoSeguro;
    private Double montoAsegurado;
    private Double primaMensual;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaInicio;

    private String estadoPoliza;
    private boolean renovacionAutomatica;
    private String descripcion;

    private Cliente cliente;
    private Long clienteId;

    public Poliza() {
    }

    public Poliza(Long id, String numeroPoliza, String tipoSeguro, Double montoAsegurado,
                  Double primaMensual, LocalDate fechaInicio, String estadoPoliza,
                  boolean renovacionAutomatica, String descripcion, Cliente cliente) {
        this.id = id;
        this.numeroPoliza = numeroPoliza;
        this.tipoSeguro = tipoSeguro;
        this.montoAsegurado = montoAsegurado;
        this.primaMensual = primaMensual;
        this.fechaInicio = fechaInicio;
        this.estadoPoliza = estadoPoliza;
        this.renovacionAutomatica = renovacionAutomatica;
        this.descripcion = descripcion;
        this.cliente = cliente;
        this.clienteId = cliente != null ? cliente.getId() : null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroPoliza() {
        return numeroPoliza;
    }

    public void setNumeroPoliza(String numeroPoliza) {
        this.numeroPoliza = numeroPoliza;
    }

    public String getTipoSeguro() {
        return tipoSeguro;
    }

    public void setTipoSeguro(String tipoSeguro) {
        this.tipoSeguro = tipoSeguro;
    }

    public Double getMontoAsegurado() {
        return montoAsegurado;
    }

    public void setMontoAsegurado(Double montoAsegurado) {
        this.montoAsegurado = montoAsegurado;
    }

    public Double getPrimaMensual() {
        return primaMensual;
    }

    public void setPrimaMensual(Double primaMensual) {
        this.primaMensual = primaMensual;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getEstadoPoliza() {
        return estadoPoliza;
    }

    public void setEstadoPoliza(String estadoPoliza) {
        this.estadoPoliza = estadoPoliza;
    }

    public boolean isRenovacionAutomatica() {
        return renovacionAutomatica;
    }

    public void setRenovacionAutomatica(boolean renovacionAutomatica) {
        this.renovacionAutomatica = renovacionAutomatica;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
        this.clienteId = cliente != null ? cliente.getId() : null;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getDescripcionBreve() {
        if (descripcion == null || descripcion.isBlank()) {
            return "Sin descripción";
        }

        if (descripcion.length() <= 55) {
            return descripcion;
        }

        return descripcion.substring(0, 55) + "...";
    }
}