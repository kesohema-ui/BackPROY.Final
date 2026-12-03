package com.ejemplo.controller;

import com.ejemplo.model.Cuenta;
import com.ejemplo.model.Usuario;
import com.ejemplo.service.CuentaService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class CuentaController {

    private final CuentaService cuentaService = new CuentaService();

    private Usuario usuario;

    @FXML
    private VBox contenedorCuentas;

    @FXML
    private Label lblNombreTitularCuenta;

    public void setUsuario(Usuario usuario) {

        this.usuario = usuario;

        if (usuario == null) {
            mostrarMensaje("No se recibió información del usuario.");
            return;
        }

        lblNombreTitularCuenta.setText(
            usuario.getNombre() + " " + usuario.getApellido()
        );

        cargarCuentas();
    }

    private void cargarCuentas() {

        try {

            List<Cuenta> cuentas =
                cuentaService.buscarCuentaPorUsuario(
                    usuario.getIdUsuario()
                );

            contenedorCuentas.getChildren().clear();

            if (cuentas.isEmpty()) {

                contenedorCuentas.getChildren().add(
                    new Label("No tienes cuentas registradas.")
                );

                return;
            }

            for (Cuenta cuenta : cuentas) {

                contenedorCuentas.getChildren().add(
                    crearTarjetaCuenta(cuenta)
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();
            mostrarMensaje("No se pudieron consultar tus cuentas.");
        }
    }

    private VBox crearTarjetaCuenta(Cuenta cuenta) {

        VBox tarjeta = new VBox(12);
        tarjeta.getStyleClass().add("tarjeta-saldo");

        Label tipo = new Label(cuenta.getTipoCuenta());

        Label numero = new Label(
            "Cuenta terminación •••• " +
            obtenerUltimosDigitos(cuenta.getNumeroCuenta())
        );

        Label tituloSaldo = new Label("Saldo disponible");

        Label saldo = new Label(
            formatearSaldo(cuenta.getSaldo())
        );

        saldo.getStyleClass().add("cantidad-saldo");

        Label estado = new Label(
            "Estado: " + cuenta.getEstado()
        );

        tarjeta.getChildren().addAll(
            tipo,
            numero,
            tituloSaldo,
            saldo,
            estado
        );

        return tarjeta;
    }

    private String obtenerUltimosDigitos(String numero) {

        if (numero == null || numero.length() <= 4) {
            return numero == null ? "----" : numero;
        }

        return numero.substring(numero.length() - 4);
    }

    private String formatearSaldo(BigDecimal saldo) {

        NumberFormat formato = NumberFormat.getCurrencyInstance(
            new Locale("es", "MX")
        );

        return formato.format(
            saldo == null ? BigDecimal.ZERO : saldo
        );
    }

    private void mostrarMensaje(String contenido) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Mis cuentas");
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }
}

