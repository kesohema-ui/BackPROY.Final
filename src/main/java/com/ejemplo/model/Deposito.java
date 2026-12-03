package com.ejemplo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Deposito {

    private int idDeposito;
    private int idCuenta;
    private BigDecimal cantidad;
    private String descripcion;
    private LocalDateTime fecha;

    //crear depósito
    public Deposito(int idCuenta, BigDecimal cantidad, String descripcion) {

        this.idCuenta = idCuenta;
        this.cantidad = cantidad;
        this.descripcion = descripcion;
        this.fecha = LocalDateTime.now();
    }

    //depósito de MySQL
    public Deposito(int idDeposito, int idCuenta, BigDecimal cantidad,
                    String descripcion, LocalDateTime fecha) {

        this(idCuenta, cantidad, descripcion);
        this.idDeposito = idDeposito;
        this.fecha = fecha;
    }

    public int getIdDeposito() {
        return idDeposito;
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}

