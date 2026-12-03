package com.ejemplo.service;

import com.ejemplo.dao.DepositoDAO;
import com.ejemplo.model.Deposito;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class DepositoService {

    private final DepositoDAO depositoDAO;

    public DepositoService() {
        this.depositoDAO = new DepositoDAO();
    }

    // CONSULTAR DEPÓSITOS
    public List<Deposito> buscarDepositosPorCuenta(int idCuenta)
            throws SQLException {

        if (idCuenta <= 0) {
            throw new IllegalArgumentException(
                "El ID de la cuenta no es válido."
            );
        }

        return depositoDAO.buscarPorCuenta(idCuenta);
    }

    // REGISTRAR DEPÓSITO
    public void registrarDeposito(
            int idCuenta,
            int idUsuario,
            BigDecimal cantidad,
            String descripcion
    ) throws SQLException {

        if (idCuenta <= 0 || idUsuario <= 0) {
            throw new IllegalArgumentException(
                "La cuenta o el usuario no son válidos."
            );
        }

        if (cantidad == null ||
                cantidad.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "El depósito debe ser mayor a cero."
            );
        }

        if (cantidad.scale() > 2) {
            throw new IllegalArgumentException(
                "El depósito solo admite dos decimales."
            );
        }

        if (descripcion == null || descripcion.isBlank()) {
            descripcion = "Depósito";
        }

        depositoDAO.registrarDeposito(
            idCuenta,
            idUsuario,
            cantidad,
            descripcion.trim()
        );
    }
}
