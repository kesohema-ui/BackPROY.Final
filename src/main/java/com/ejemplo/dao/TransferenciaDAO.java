package com.ejemplo.dao;

import com.ejemplo.model.Transferencia;
import com.ejemplo.util.ConexionBD;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransferenciaDAO {

    // REGISTRAR TRANSFERENCIA
public void registrarTransferencia(
        int idCuentaOrigen,
        int idCuentaDestino,
        int idUsuario,
        BigDecimal cantidad,
        String descripcion
) throws SQLException {

    // Validaciones básicas
    if (idCuentaOrigen <= 0 || idCuentaDestino <= 0 || idUsuario <= 0) {
        throw new IllegalArgumentException("Los datos de las cuentas no son válidos.");
    }

    if (idCuentaOrigen == idCuentaDestino) {
        throw new IllegalArgumentException(
            "No puedes transferir dinero a la misma cuenta."
        );
    }

    if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException(
            "El importe debe ser mayor a cero."
        );
    }

    if (cantidad.scale() > 2) {
        throw new IllegalArgumentException(
            "El importe solo admite dos decimales."
        );
    }

    if (descripcion == null || descripcion.isBlank()) {
        descripcion = "Transferencia";
    }

    descripcion = descripcion.trim();

    if (descripcion.length() > 150) {
        throw new IllegalArgumentException(
            "El concepto no puede superar los 150 caracteres."
        );
    }

    String sqlBloquearCuentas = """
        SELECT ID_CUENTAS, ID_USUARIOS, SALDO
        FROM CUENTAS
        WHERE ID_CUENTAS IN (?, ?)
        ORDER BY ID_CUENTAS
        FOR UPDATE
        """;

    String sqlDescontar = """
        UPDATE CUENTAS
        SET SALDO = SALDO - ?
        WHERE ID_CUENTAS = ?
          AND ID_USUARIOS = ?
          AND SALDO >= ?
        """;

    String sqlAbonar = """
        UPDATE CUENTAS
        SET SALDO = SALDO + ?
        WHERE ID_CUENTAS = ?
        """;

    String sqlRegistrar = """
        INSERT INTO TRANSFERENCIAS
        (CUENTA_ORIGEN, CUENTA_DESTINO, CANTIDAD, DESCRIPCION, FECHA)
        VALUES (?, ?, ?, ?, NOW())
        """;

    try (Connection conexion = ConexionBD.obtenerConexion()) {

        conexion.setAutoCommit(false);

        try {

            BigDecimal saldoOrigen = null;
            boolean origenValido = false;
            boolean destinoExiste = false;

            // 1. Bloquear las cuentas y comprobar su existencia
            try (PreparedStatement consulta =
                    conexion.prepareStatement(sqlBloquearCuentas)) {

                consulta.setInt(1, idCuentaOrigen);
                consulta.setInt(2, idCuentaDestino);

                try (ResultSet resultado = consulta.executeQuery()) {

                    while (resultado.next()) {

                        int idCuenta = resultado.getInt("ID_CUENTAS");

                        if (idCuenta == idCuentaOrigen) {

                            saldoOrigen = resultado.getBigDecimal("SALDO");

                            origenValido =
                                resultado.getInt("ID_USUARIOS") == idUsuario;

                        }

                        if (idCuenta == idCuentaDestino) {
                            destinoExiste = true;
                        }
                    }
                }
            }

            if (!origenValido) {
                throw new IllegalArgumentException(
                    "La cuenta de origen no pertenece al usuario."
                );
            }

            if (!destinoExiste) {
                throw new IllegalArgumentException(
                    "La cuenta de destino no existe."
                );
            }

            if (saldoOrigen == null ||
                    saldoOrigen.compareTo(cantidad) < 0) {

                throw new IllegalArgumentException(
                    "No tienes saldo suficiente para realizar la transferencia."
                );
            }

            // 2. Descontar dinero de la cuenta de origen
            try (PreparedStatement actualizar =
                    conexion.prepareStatement(sqlDescontar)) {

                actualizar.setBigDecimal(1, cantidad);
                actualizar.setInt(2, idCuentaOrigen);
                actualizar.setInt(3, idUsuario);
                actualizar.setBigDecimal(4, cantidad);

                if (actualizar.executeUpdate() != 1) {
                    throw new SQLException(
                        "No se pudo descontar el saldo de origen."
                    );
                }
            }

            // 3. Abonar dinero a la cuenta destino
            try (PreparedStatement actualizar =
                    conexion.prepareStatement(sqlAbonar)) {

                actualizar.setBigDecimal(1, cantidad);
                actualizar.setInt(2, idCuentaDestino);

                if (actualizar.executeUpdate() != 1) {
                    throw new SQLException(
                        "No se pudo abonar el saldo de destino."
                    );
                }
            }

            // 4. Registrar la transferencia
            try (PreparedStatement insertar =
                    conexion.prepareStatement(sqlRegistrar)) {

                insertar.setInt(1, idCuentaOrigen);
                insertar.setInt(2, idCuentaDestino);
                insertar.setBigDecimal(3, cantidad);
                insertar.setString(4, descripcion);

                insertar.executeUpdate();
            }

            // 5. Confirmar las tres operaciones
            conexion.commit();

        } catch (SQLException | RuntimeException e) {

            conexion.rollback();
            throw e;
        }
    }
}

    public List<Transferencia> buscarPorCuenta(int idCuenta)
            throws SQLException {

        String sql = """
                SELECT ID_TRANSFERENCIAS,
                       CUENTA_ORIGEN,
                       CUENTA_DESTINO,
                       CANTIDAD,
                       DESCRIPCION,
                       FECHA
                FROM TRANSFERENCIAS
                WHERE CUENTA_ORIGEN = ?
                   OR CUENTA_DESTINO = ?
                ORDER BY FECHA DESC
                """;

        List<Transferencia> transferencias = new ArrayList<>();

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setInt(1, idCuenta);
            consulta.setInt(2, idCuenta);

            try (ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Timestamp fecha = resultado.getTimestamp("FECHA");

                    Transferencia transferencia = new Transferencia(
                            resultado.getInt("ID_TRANSFERENCIAS"),
                            resultado.getInt("CUENTA_ORIGEN"),
                            resultado.getInt("CUENTA_DESTINO"),
                            resultado.getBigDecimal("CANTIDAD"),
                            resultado.getString("DESCRIPCION"),
                            fecha != null ? fecha.toLocalDateTime() : null
                    );

                    transferencias.add(transferencia);
                }
            }
        }

        return transferencias;
    }
}
