package com.ejemplo.service;

import com.ejemplo.dao.UsuarioDAO;
import com.ejemplo.dao.CuentaDAO;
import com.ejemplo.model.Usuario;
import com.ejemplo.model.Cuenta;
import com.ejemplo.util.ConexionBD;

import java.sql.Connection;
import java.sql.SQLException;
import java.security.SecureRandom;

public class UsuarioService {

    private final UsuarioDAO usuarioDAO;
    private final CuentaDAO cuentaDAO;
    private final SecureRandom random;

    // Constructor
    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
        this.cuentaDAO = new CuentaDAO();
        this.random = new SecureRandom();
    }

    // Buscar usuario por correo
    public Usuario buscarUsuario(String correo) throws SQLException {

        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException(
                    "El correo no puede estar vacío."
            );
        }

        return usuarioDAO.buscarPorCorreo(correo.trim());
    }

    // Registrar usuario y crear su primera cuenta bancaria
    public void registrarUsuario(Usuario usuario) throws SQLException {

        // Validar usuario
        validarUsuario(usuario);

        // Comprobar si el correo ya existe
        if (usuarioDAO.buscarPorCorreo(usuario.getCorreo().trim()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe una cuenta registrada con ese correo."
            );
        }

        // Iniciar transacción
        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // 1. Registrar usuario
                usuarioDAO.registrarUsuario(conexion, usuario);

                // 2. Generar número de cuenta
                String numeroCuenta = generarNumeroCuenta();

                // 3. Crear cuenta de ahorro con saldo inicial de cero
                Cuenta cuenta = new Cuenta(
                        usuario.getIdUsuario(),
                        numeroCuenta,
                        "AHORRO"
                );

                // 4. Registrar cuenta usando la misma conexión
                cuentaDAO.registrarCuenta(conexion, cuenta);

                // 5. Confirmar ambas operaciones
                conexion.commit();

            } catch (SQLException | RuntimeException e) {

                // Si algo falla, deshacer ambas operaciones
                conexion.rollback();

                throw e;
            }
        }
    }

    // Validar datos del usuario
    private void validarUsuario(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Los datos del usuario no son válidos."
            );
        }

        if (usuario.getNombre() == null
                || usuario.getNombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        if (usuario.getApellido() == null
                || usuario.getApellido().isBlank()) {
            throw new IllegalArgumentException(
                    "El apellido es obligatorio."
            );
        }

        if (usuario.getCorreo() == null
                || usuario.getCorreo().isBlank()) {
            throw new IllegalArgumentException(
                    "El correo es obligatorio."
            );
        }

        if (usuario.getTelefono() == null
                || usuario.getTelefono().isBlank()) {
            throw new IllegalArgumentException(
                    "El teléfono es obligatorio."
            );
        }

        if (usuario.getContrasena() == null
                || usuario.getContrasena().isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña es obligatoria."
            );
        }
    }

    // Generar número de cuenta de 10 dígitos
    private String generarNumeroCuenta() throws SQLException {

        for (int intento = 0; intento < 10; intento++) {

            StringBuilder numero = new StringBuilder();

            // El primer dígito no puede ser cero
            numero.append(random.nextInt(9) + 1);

            // Generar los otros nueve dígitos
            for (int i = 0; i < 9; i++) {
                numero.append(random.nextInt(10));
            }

            String numeroCuenta = numero.toString();

            // Comprobar que el número no esté registrado
            if (cuentaDAO.buscarPorNumero(numeroCuenta) == null) {
                return numeroCuenta;
            }
        }

        throw new SQLException(
                "No se pudo generar un número de cuenta disponible."
        );
    }
}
