package com.ejemplo.dao;

import com.ejemplo.model.Usuario;
import com.ejemplo.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UsuarioDAO {

    // Buscar usuario por correo
    public Usuario buscarPorCorreo(String correo) throws SQLException {

        String sql = """
                SELECT ID_USUARIOS,
                       NOMBRE_USUARIO,
                       APELLIDO_USUARIO,
                       CORREO,
                       TELEFONO,
                       DIRECCION,
                       CONTRASEÑA
                FROM USUARIOS
                WHERE CORREO = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, correo);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {

                    return new Usuario(
                            resultado.getInt("ID_USUARIOS"),
                            resultado.getString("NOMBRE_USUARIO"),
                            resultado.getString("APELLIDO_USUARIO"),
                            resultado.getString("CORREO"),
                            resultado.getString("TELEFONO"),
                            resultado.getString("DIRECCION"),
                            resultado.getString("CONTRASEÑA")
                    );
                }
            }
        }

        return null;
    }

    // Registrar usuario utilizando una conexión compartida
    public void registrarUsuario(
            Connection conexion,
            Usuario usuario
    ) throws SQLException {

        String sql = """
                INSERT INTO USUARIOS (
                    NOMBRE_USUARIO,
                    APELLIDO_USUARIO,
                    CORREO,
                    TELEFONO,
                    DIRECCION,
                    CONTRASEÑA
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement consulta = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            consulta.setString(1, usuario.getNombre());
            consulta.setString(2, usuario.getApellido());
            consulta.setString(3, usuario.getCorreo());
            consulta.setString(4, usuario.getTelefono());
            consulta.setString(5, usuario.getDireccion());
            consulta.setString(6, usuario.getContrasena());

            consulta.executeUpdate();

            try (ResultSet resultado = consulta.getGeneratedKeys()) {

                if (resultado.next()) {
                    usuario.setIdUsuario(resultado.getInt(1));
                } else {
                    throw new SQLException(
                            "No se pudo recuperar el ID del usuario."
                    );
                }
            }
        }
    }

    // Registrar usuario con una conexión independiente
    public void registrarUsuario(Usuario usuario) throws SQLException {

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            registrarUsuario(conexion, usuario);
        }
    }
}
