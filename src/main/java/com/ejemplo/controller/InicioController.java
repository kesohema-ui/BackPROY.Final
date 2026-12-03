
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

public class InicioController {

    private final CuentaService cuentaService = new CuentaService();

    private Usuario usuario;

    @FXML
    private Label lblBienvenido;

    @FXML
    private Label lblSaldoTotal;

    @FXML
    private Label lblCantidadCuentas;

    @FXML
    private VBox contenedorResumenCuentas;

    public void setUsuario(Usuario usuario) {

        this.usuario = usuario;

        if (usuario != null) {

            lblBienvenido.setText(
                "Bienvenido, " + usuario.getNombre()
            );

            cargarResumenCuentas();
        }
    }

    private void cargarResumenCuentas() {

        try {

            List<Cuenta> cuentas =
                cuentaService.buscarCuentaPorUsuario(
                    usuario.getIdUsuario()
                );

            BigDecimal saldoTotal = BigDecimal.ZERO;

            contenedorResumenCuentas.getChildren().clear();

            for (Cuenta cuenta : cuentas) {

                BigDecimal saldo = cuenta.getSaldo() == null
                    ? BigDecimal.ZERO
                    : cuenta.getSaldo();

                saldoTotal = saldoTotal.add(saldo);

                Label informacion = new Label(
                    cuenta.getTipoCuenta()
                    + " •••• "
                    + obtenerUltimosDigitos(cuenta.getNumeroCuenta())
                    + "  |  "
                    + formatearSaldo(saldo)
                );

                contenedorResumenCuentas.getChildren().add(
                    informacion
                );
            }

            lblSaldoTotal.setText(formatearSaldo(saldoTotal));

            lblCantidadCuentas.setText(
                cuentas.size() + " cuenta(s) registradas"
            );

            if (cuentas.isEmpty()) {
                contenedorResumenCuentas.getChildren().add(
                    new Label("No tienes cuentas registradas.")
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            mostrarError(
                "No se pudo consultar el resumen de tus cuentas."
            );
        }
    }

    private String formatearSaldo(BigDecimal saldo) {

        NumberFormat formato = NumberFormat.getCurrencyInstance(
            new Locale("es", "MX")
        );

        return formato.format(saldo);
    }

    private String obtenerUltimosDigitos(String numero) {

        if (numero == null || numero.length() <= 4) {
            return numero == null ? "----" : numero;
        }

        return numero.substring(numero.length() - 4);
    }

    private void mostrarError(String contenido) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("Resumen bancario");
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }
}
