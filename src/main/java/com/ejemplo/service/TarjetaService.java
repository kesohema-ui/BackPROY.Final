
package com.ejemplo.service;

import com.ejemplo.dao.TarjetaDAO;
import com.ejemplo.dao.CuentaDAO;
import com.ejemplo.model.Tarjeta;
import com.ejemplo.model.Cuenta;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.security.SecureRandom;

public class TarjetaService {

    private final TarjetaDAO tarjetaDAO;
    private final CuentaDAO cuentaDAO;
    private final SecureRandom random;

    public TarjetaService() {
        this.tarjetaDAO = new TarjetaDAO();
        this.cuentaDAO = new CuentaDAO();
        this.random = new SecureRandom();
    }

    // Consultar tarjetas de un usuario
    public List<Tarjeta> buscarTarjetasPorUsuario(int idUsuario)
            throws SQLException {

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El ID del usuario no es válido."
            );
        }

        return tarjetaDAO.buscarPorUsuario(idUsuario);
    }

    // Solicitar tarjeta de débito
    public Tarjeta solicitarTarjeta(int idUsuario) throws SQLException {

        if (idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El ID del usuario no es válido."
            );
        }

        // Buscar cuentas del usuario
        List<Cuenta> cuentas = cuentaDAO.buscarPorUsuario(idUsuario);

        Cuenta cuentaSeleccionada = null;

        for (Cuenta cuenta : cuentas) {

            if ("AHORRO".equalsIgnoreCase(cuenta.getTipoCuenta())
                    && "ACTIVA".equalsIgnoreCase(cuenta.getEstado())) {

                cuentaSeleccionada = cuenta;
                break;
            }
        }

        if (cuentaSeleccionada == null) {
            throw new IllegalArgumentException(
                    "No tienes una cuenta de ahorro activa para solicitar una tarjeta."
            );
        }

        // Comprobar si ya tiene tarjeta de débito para esa cuenta
        List<Tarjeta> tarjetas =
                tarjetaDAO.buscarPorUsuario(idUsuario);

        for (Tarjeta tarjeta : tarjetas) {

            if (tarjeta.getIdCuenta() == cuentaSeleccionada.getIdCuenta()
                    && "DEBITO".equalsIgnoreCase(tarjeta.getTipoTarjeta())
                    && "ACTIVA".equalsIgnoreCase(tarjeta.getEstado())) {

                throw new IllegalArgumentException(
                        "Esta cuenta ya tiene una tarjeta de débito activa."
                );
            }
        }

        // Generar número ficticio
        String numeroTarjeta = generarNumeroTarjeta();

        // Fecha de vencimiento: cinco años
        LocalDate vencimiento = LocalDate.now().plusYears(5);

        // Crear tarjeta
        Tarjeta tarjeta = new Tarjeta(
                cuentaSeleccionada.getIdCuenta(),
                numeroTarjeta,
                "DEBITO",
                vencimiento
        );

        // Guardar tarjeta
        tarjetaDAO.registrarTarjeta(tarjeta);

        return tarjeta;
    }

    // Generar número ficticio de 16 dígitos
    private String generarNumeroTarjeta() throws SQLException {

        for (int intento = 0; intento < 20; intento++) {

            StringBuilder numero = new StringBuilder();

            for (int i = 0; i < 16; i++) {
                numero.append(random.nextInt(10));
            }

            String numeroTarjeta = numero.toString();

            if (!tarjetaDAO.existeNumeroTarjeta(numeroTarjeta)) {
                return numeroTarjeta;
            }
        }

        throw new SQLException(
                "No se pudo generar un número de tarjeta disponible."
        );
    }

    // Registrar una tarjeta manualmente
    public void registrarTarjeta(Tarjeta tarjeta)
            throws SQLException {

        if (tarjeta == null) {
            throw new IllegalArgumentException(
                    "La información de la tarjeta no es válida."
            );
        }

        if (tarjeta.getIdCuenta() <= 0) {
            throw new IllegalArgumentException(
                    "La cuenta asociada no es válida."
            );
        }

        if (tarjeta.getNumeroTarjeta() == null
                || !tarjeta.getNumeroTarjeta().matches("\\d{16}")) {
            throw new IllegalArgumentException(
                    "El número de tarjeta debe contener 16 dígitos."
            );
        }

        if (!"DEBITO".equals(tarjeta.getTipoTarjeta())
                && !"CREDITO".equals(tarjeta.getTipoTarjeta())) {
            throw new IllegalArgumentException(
                    "El tipo de tarjeta no es válido."
            );
        }

        if (tarjeta.getFechaVencimiento() == null
                || !tarjeta.getFechaVencimiento().isAfter(
                        LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de vencimiento debe ser futura."
            );
        }

        tarjetaDAO.registrarTarjeta(tarjeta);
    }
}
