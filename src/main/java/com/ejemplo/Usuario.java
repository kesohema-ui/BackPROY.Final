package com.ejemplo;

public class Usuario {

    // Atributos del usuario
    private String nombre;
    private String correo;
    private String telefono;
    private String password;
    private double saldo;

     // Constructor
    public Usuario(String nombre, String correo, String telefono, String password, double saldo) {
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.password = password;
        this.saldo = saldo;
    }
    // Consultar saldo
    public double getSaldo() {
        return saldo;
    }

    // Depositar dinero
    public void depositar(double cantidad) {
        if (cantidad > 0) {
            saldo = saldo + cantidad;
        }
    }

    // Retirar dinero
    public boolean retirar(double cantidad) {
        if (cantidad > 0 && cantidad <= saldo) {
            saldo = saldo - cantidad;
            return true;
        } else {
            return false;
        }
    } 
}