package com.ejemplo.model;

public class Usuario {

    // Atributos privados
    private int idUsuario;
    private String nombre;
    private String apellido;
    private String correo;
    private String telefono;
    private String direccion;
    private String contrasena;

    // Constructor para registrar un usuario nuevo
    public Usuario(String nombre, String apellido, String correo,
                   String telefono, String direccion, String contrasena) {

        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.telefono = telefono;
        this.direccion = direccion;
        this.contrasena = contrasena;
    }

    public Usuario(int idUsuario, String nombre, String apellido,
                   String correo, String telefono, String direccion,
                   String contrasena) {

        this(nombre, apellido, correo, telefono, direccion, contrasena);
        this.idUsuario = idUsuario;
    }


    public int getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getContrasena() {
        return contrasena;
    }

    // ASIGNACIÓN DE ID DE MySQL
    public void setIdUsuario(int idUsuario) {
        if (idUsuario > 0) {
            this.idUsuario = idUsuario;
        }
    }
}
