package com.ejemplo.dao;

import com.ejemplo.model.Cuenta;
import com.ejemplo.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CuentaDAO {

    // Buscar cuenta por número
    public Cuenta buscarPorNumero(String numeroCuenta)
            throws SQLException {

        String sql = """
                SELECT ID_CUENTAS, ID_USUARIOS, NUMERO_CUENTA,
                       TIPO_CUENTA, SALDO, ESTADO
                FROM CUENTAS
                WHERE NUMERO_CUENTA = ?
                """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, numeroCuenta);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {
                    return new Cuenta(
                            resultado.getInt("ID_CUENTAS"),
                            resultado.getInt("ID_USUARIOS"),
                            resultado.getString("NUMERO_CUENTA"),
                            resultado.getString("TIPO_CUENTA"),
                            resultado.getBigDecimal("SALDO"),
                            resultado.getString("ESTADO")
                    );
                }
            }
        }

        return null;
    }

    // Buscar cuentas de un usuario
    public List<Cuenta> buscarPorUsuario(int idUsuario)
            throws SQLException {

        String sql = """
                SELECT ID_CUENTAS, ID_USUARIOS, NUMERO_CUENTA,
                       TIPO_CUENTA, SALDO, ESTADO
                FROM CUENTAS
                WHERE ID_USUARIOS = ?
                ORDER BY ID_CUENTAS
                """;

        List<Cuenta> cuentas = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setInt(1, idUsuario);

            try (ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Cuenta cuenta = new Cuenta(
                            resultado.getInt("ID_CUENTAS"),
                            resultado.getInt("ID_USUARIOS"),
                            resultado.getString("NUMERO_CUENTA"),
                            resultado.getString("TIPO_CUENTA"),
                            resultado.getBigDecimal("SALDO"),
                            resultado.getString("ESTADO")
                    );

                    cuentas.add(cuenta);
                }
            }
        }

        return cuentas;
    }

    // Registrar cuenta utilizando una conexión compartida
    public int registrarCuenta(
            Connection conexion,
            Cuenta cuenta
    ) throws SQLException {

        String sql = """
                INSERT INTO CUENTAS (
                    ID_USUARIOS,
                    NUMERO_CUENTA,
                    TIPO_CUENTA,
                    SALDO,
                    ESTADO
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement consulta = conexion.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            consulta.setInt(1, cuenta.getIdUsuario());
            consulta.setString(2, cuenta.getNumeroCuenta());
            consulta.setString(3, cuenta.getTipoCuenta());
            consulta.setBigDecimal(4, cuenta.getSaldo());
            consulta.setString(5, cuenta.getEstado());

            consulta.executeUpdate();

            try (ResultSet resultado = consulta.getGeneratedKeys()) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException(
                "No se pudo recuperar el ID de la cuenta creada."
        );
    }

    // Registrar cuenta con una conexión independiente
    public int registrarCuenta(Cuenta cuenta) throws SQLException {

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            return registrarCuenta(conexion, cuenta);
        }
    }
}
