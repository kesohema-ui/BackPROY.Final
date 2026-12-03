package com.ejemplo.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transferencia {

    private int idTransferencia;
    private int idCuentaOrigen;
    private int idCuentaDestino;
    private BigDecimal cantidad;
    private String descripcion;
    private LocalDateTime fecha;

    //crear una transferencia
    public Transferencia(int idCuentaOrigen, int idCuentaDestino,
                         BigDecimal cantidad, String descripcion) {

        this.idCuentaOrigen = idCuentaOrigen;
        this.idCuentaDestino = idCuentaDestino;
        this.cantidad = cantidad;
        this.descripcion = descripcion;
        this.fecha = LocalDateTime.now();
    }

    //transferencia de MySQL
    public Transferencia(int idTransferencia, int idCuentaOrigen,
                         int idCuentaDestino, BigDecimal cantidad,
                         String descripcion, LocalDateTime fecha) {

        this(idCuentaOrigen, idCuentaDestino, cantidad, descripcion);
        this.idTransferencia = idTransferencia;
        this.fecha = fecha;
    }

    public int getIdTransferencia() {
        return idTransferencia;
    }

    public int getIdCuentaOrigen() {
        return idCuentaOrigen;
    }

    public int getIdCuentaDestino() {
        return idCuentaDestino;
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

