
package com.ejemplo.model;

import java.math.BigDecimal;

public class Cuenta {

    // Atributos
    private int idCuenta;
    private int idUsuario;
    private String numeroCuenta;
    private String tipoCuenta;
    private BigDecimal saldo;
    private String estado;

    // Constructor vacío
    public Cuenta() {
    }

    // Constructor para crear una cuenta nueva
    public Cuenta(int idUsuario, String numeroCuenta,
                  String tipoCuenta) {

        this.idUsuario = idUsuario;
        this.numeroCuenta = numeroCuenta;
        this.tipoCuenta = tipoCuenta;
        this.saldo = BigDecimal.ZERO;
        this.estado = "ACTIVA";
    }

    // Constructor para recuperar una cuenta desde MySQL
    public Cuenta(int idCuenta, int idUsuario,
                  String numeroCuenta, String tipoCuenta,
                  BigDecimal saldo, String estado) {

        this.idCuenta = idCuenta;
        this.idUsuario = idUsuario;
        this.numeroCuenta = numeroCuenta;
        this.tipoCuenta = tipoCuenta;
        this.saldo = saldo;
        this.estado = estado;
    }

    // Getters
    public int getIdCuenta() {
        return idCuenta;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public String getEstado() {
        return estado;
    }

    // Setter
    public void setSaldo(BigDecimal saldo) {
        if (saldo != null && saldo.compareTo(BigDecimal.ZERO) >= 0) {
            this.saldo = saldo;
        }
    }
}
