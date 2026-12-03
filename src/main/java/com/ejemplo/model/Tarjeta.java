package com.ejemplo.model;

import java.time.LocalDate;

public class Tarjeta {

    private int idTarjeta;
    private int idCuenta;
    private String numeroTarjeta;
    private String tipoTarjeta;
    private LocalDate fechaVencimiento;
    private String estado;

    // Constructor para crear una tarjeta
    public Tarjeta(int idCuenta, String numeroTarjeta,
                   String tipoTarjeta, LocalDate fechaVencimiento) {

        this.idCuenta = idCuenta;
        this.numeroTarjeta = numeroTarjeta;
        this.tipoTarjeta = tipoTarjeta;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = "ACTIVA";
    }

    // Constructor para consultar una tarjeta existente
    public Tarjeta(int idTarjeta, int idCuenta,
                   String numeroTarjeta, String tipoTarjeta,
                   LocalDate fechaVencimiento, String estado) {

        this.idTarjeta = idTarjeta;
        this.idCuenta = idCuenta;
        this.numeroTarjeta = numeroTarjeta;
        this.tipoTarjeta = tipoTarjeta;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
    }

    public int getIdTarjeta() {
        return idTarjeta;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public String getNumeroTarjeta() {
        return numeroTarjeta;
    }

    public String getTipoTarjeta() {
        return tipoTarjeta;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
