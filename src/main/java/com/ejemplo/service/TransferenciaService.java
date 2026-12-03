package com.ejemplo.service;

import com.ejemplo.dao.TransferenciaDAO;
import com.ejemplo.model.Transferencia;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TransferenciaService {

    private final TransferenciaDAO transferenciaDAO;

    public TransferenciaService() {
        this.transferenciaDAO = new TransferenciaDAO();
    }

    // CONSULTAR TRANSFERENCIAS
    public List<Transferencia> buscarTransferenciasPorCuenta(int idCuenta)
            throws SQLException {

        if (idCuenta <= 0) {
            throw new IllegalArgumentException(
                "El ID de la cuenta no es válido."
            );
        }

        return transferenciaDAO.buscarPorCuenta(idCuenta);
    }

    // REGISTRAR TRANSFERENCIA
    public void registrarTransferencia(
            int idCuentaOrigen,
            int idCuentaDestino,
            int idUsuario,
            BigDecimal cantidad,
            String descripcion
    ) throws SQLException {

        if (idCuentaOrigen <= 0 ||
                idCuentaDestino <= 0 ||
                idUsuario <= 0) {

            throw new IllegalArgumentException(
                "Los datos de las cuentas no son válidos."
            );
        }

        if (idCuentaOrigen == idCuentaDestino) {
            throw new IllegalArgumentException(
                "No puedes transferir a la misma cuenta."
            );
        }

        if (cantidad == null ||
                cantidad.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "El importe debe ser mayor a cero."
            );
        }

        transferenciaDAO.registrarTransferencia(
            idCuentaOrigen,
            idCuentaDestino,
            idUsuario,
            cantidad,
            descripcion
        );
    }
}