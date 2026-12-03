package com.ejemplo.service;

import com.ejemplo.dao.CuentaDAO;
import com.ejemplo.model.Cuenta;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.List;

public class CuentaService {

    private final CuentaDAO cuentaDAO;
    private final SecureRandom random;

    public CuentaService() {
        this.cuentaDAO = new CuentaDAO();
        this.random = new SecureRandom();
    }

    // Buscar cuenta por número
    public Cuenta buscarCuenta(String numeroCuenta) throws SQLException {

        if (numeroCuenta == null || numeroCuenta.isBlank()) {
            throw new IllegalArgumentException(
                    "El número de cuenta no puede estar vacío."
            );
        }

        return cuentaDAO.buscarPorNumero(numeroCuenta.trim());
    }

    // Buscar cuentas de un usuario
    public List<Cuenta> buscarCuentaPorUsuario(int idUsuario)
            throws SQLException {

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El ID del usuario no es válido."
            );
        }

        return cuentaDAO.buscarPorUsuario(idUsuario);
    }

    // Crear cuenta de ahorro para un usuario
    public Cuenta crearCuenta(int idUsuario) throws SQLException {

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El ID del usuario no es válido."
            );
        }

        String numeroCuenta;
        int intentos = 0;

        do {
            numeroCuenta = generarNumeroCuenta();
            intentos++;

            if (intentos > 10) {
                throw new SQLException(
                        "No fue posible generar un número de cuenta único."
                );
            }

        } while (cuentaDAO.buscarPorNumero(numeroCuenta) != null);

        Cuenta cuenta = new Cuenta(
                idUsuario,
                numeroCuenta,
                "AHORRO"
        );

        cuenta.setSaldo(BigDecimal.ZERO);

        int idCuenta = cuentaDAO.registrarCuenta(cuenta);

        return new Cuenta(
                idCuenta,
                idUsuario,
                numeroCuenta,
                "AHORRO",
                BigDecimal.ZERO,
                "ACTIVA"
        );
    }

    // Generar número de cuenta de 10 dígitos
    private String generarNumeroCuenta() {

        StringBuilder numero = new StringBuilder();

        numero.append(1 + random.nextInt(9));

        for (int i = 1; i < 10; i++) {
            numero.append(random.nextInt(10));
        }

        return numero.toString();
    }
}
