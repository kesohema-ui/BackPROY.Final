package com.ejemplo.dao;

import com.ejemplo.model.Deposito;
import com.ejemplo.util.ConexionBD;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class DepositoDAO {

    // CONSULTAR DEPÓSITOS DE UNA CUENTA
    public List<Deposito> buscarPorCuenta(int idCuenta)
            throws SQLException {

        String sql = """
                SELECT ID_DEPOSITOS,
                       ID_CUENTAS,
                       CANTIDAD,
                       DESCRIPCION,
                       FECHA
                FROM DEPOSITOS
                WHERE ID_CUENTAS = ?
                ORDER BY FECHA DESC
                """;

        List<Deposito> depositos = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setInt(1, idCuenta);

            try (ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Timestamp fecha = resultado.getTimestamp("FECHA");

                    Deposito deposito = new Deposito(
                            resultado.getInt("ID_DEPOSITOS"),
                            resultado.getInt("ID_CUENTAS"),
                            resultado.getBigDecimal("CANTIDAD"),
                            resultado.getString("DESCRIPCION"),
                            fecha != null ? fecha.toLocalDateTime() : null
                    );

                    depositos.add(deposito);
                }
            }
        }

        return depositos;
    }

    // REGISTRAR DEPÓSITO Y ACTUALIZAR SALDO
    public void registrarDeposito(
            int idCuenta,
            int idUsuario,
            BigDecimal cantidad,
            String descripcion
    ) throws SQLException {

        if (idCuenta <= 0 || idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "Los identificadores no son válidos."
            );
        }

        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero."
            );
        }

        String sqlCuenta = """
                SELECT ID_CUENTAS
                FROM CUENTAS
                WHERE ID_CUENTAS = ?
                AND ID_USUARIOS = ?
                FOR UPDATE
                """;

        String sqlActualizar = """
                UPDATE CUENTAS
                SET SALDO = SALDO + ?
                WHERE ID_CUENTAS = ?
                AND ID_USUARIOS = ?
                """;

        String sqlDeposito = """
                INSERT INTO DEPOSITOS
                (ID_CUENTAS, CANTIDAD, DESCRIPCION, FECHA)
                VALUES (?, ?, ?, NOW())
                """;

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // 1. Verificar que la cuenta pertenezca al usuario.
                try (PreparedStatement consulta =
                             conexion.prepareStatement(sqlCuenta)) {

                    consulta.setInt(1, idCuenta);
                    consulta.setInt(2, idUsuario);

                    try (ResultSet resultado = consulta.executeQuery()) {

                        if (!resultado.next()) {
                            throw new SQLException(
                                    "La cuenta no existe o no pertenece al usuario."
                            );
                        }
                    }
                }

                // 2. Actualizar el saldo.
                try (PreparedStatement actualizacion =
                             conexion.prepareStatement(sqlActualizar)) {

                    actualizacion.setBigDecimal(1, cantidad);
                    actualizacion.setInt(2, idCuenta);
                    actualizacion.setInt(3, idUsuario);

                    if (actualizacion.executeUpdate() != 1) {
                        throw new SQLException(
                                "No se pudo actualizar el saldo."
                        );
                    }
                }

                // 3. Guardar el depósito.
                try (PreparedStatement insercion =
                             conexion.prepareStatement(sqlDeposito)) {

                    insercion.setInt(1, idCuenta);
                    insercion.setBigDecimal(2, cantidad);
                    insercion.setString(3, descripcion);

                    insercion.executeUpdate();
                }

                // 4. Confirmar ambas operaciones.
                conexion.commit();

            } catch (SQLException e) {

                conexion.rollback();
                throw e;
            }
        }
    }
}

