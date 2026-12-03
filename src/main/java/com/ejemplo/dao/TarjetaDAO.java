package com.ejemplo.dao;

import com.ejemplo.model.Tarjeta;
import com.ejemplo.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TarjetaDAO {

    // Buscar todas las tarjetas de un usuario
    public List<Tarjeta> buscarPorUsuario(int idUsuario)
            throws SQLException {

        List<Tarjeta> tarjetas = new ArrayList<>();

        String sql = """
            SELECT
                T.ID_TARJETAS,
                T.ID_CUENTAS,
                T.NUMERO_TARJETA,
                T.TIPO_TARJETA,
                T.FECHA_VENCIMIENTO,
                T.ESTADO
            FROM TARJETAS T
            INNER JOIN CUENTAS C
                ON T.ID_CUENTAS = C.ID_CUENTAS
            WHERE C.ID_USUARIOS = ?
            ORDER BY T.ID_TARJETAS
            """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement statement =
                     conexion.prepareStatement(sql)) {

            statement.setInt(1, idUsuario);

            try (ResultSet resultado = statement.executeQuery()) {

                while (resultado.next()) {

                    Tarjeta tarjeta = new Tarjeta(
                        resultado.getInt("ID_TARJETAS"),
                        resultado.getInt("ID_CUENTAS"),
                        resultado.getString("NUMERO_TARJETA"),
                        resultado.getString("TIPO_TARJETA"),
                        resultado.getDate("FECHA_VENCIMIENTO").toLocalDate(),
                        resultado.getString("ESTADO")
                    );

                    tarjetas.add(tarjeta);
                }
            }
        }

        return tarjetas;
    }

    // Comprobar si un número de tarjeta ya existe
    public boolean existeNumeroTarjeta(String numeroTarjeta)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM TARJETAS
            WHERE NUMERO_TARJETA = ?
            """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta =
                     conexion.prepareStatement(sql)) {

            consulta.setString(1, numeroTarjeta);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Registrar una tarjeta nueva
    public void registrarTarjeta(Tarjeta tarjeta) throws SQLException {

        String sql = """
            INSERT INTO TARJETAS (
                ID_CUENTAS,
                NUMERO_TARJETA,
                TIPO_TARJETA,
                FECHA_VENCIMIENTO,
                ESTADO
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setInt(1, tarjeta.getIdCuenta());
            consulta.setString(2, tarjeta.getNumeroTarjeta());
            consulta.setString(3, tarjeta.getTipoTarjeta());
            consulta.setDate(4,
                java.sql.Date.valueOf(tarjeta.getFechaVencimiento()));
            consulta.setString(5, tarjeta.getEstado());

            consulta.executeUpdate();
        }
    }
}
