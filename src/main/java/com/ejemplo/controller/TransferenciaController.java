
package com.ejemplo.controller;

import com.ejemplo.model.Usuario;
import com.ejemplo.model.Cuenta;
import com.ejemplo.service.CuentaService;
import com.ejemplo.service.TransferenciaService;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TransferenciaController {

    private final CuentaService cuentaService = new CuentaService();

    private final TransferenciaService transferenciaService =
            new TransferenciaService();

    private Usuario usuario;


    @FXML
    private ComboBox<Cuenta> cmbCuentaOrigen;

    @FXML
    private TextField txtCuentaDestino;

    @FXML
    private TextField txtBeneficiario;

    @FXML
    private ComboBox<String> cmbBanco;

    @FXML
    private TextField txtCantidad;

    @FXML
    private TextField txtConcepto;


    // RECIBIR USUARIO

    public void setUsuario(Usuario usuario) {

        this.usuario = usuario;

        if (usuario == null) {
            mostrarMensaje("No se recibió información del usuario.");
            return;
        }

        cargarCuentasOrigen();
    }


    // CARGAR CUENTAS DEL USUARIO

    private void cargarCuentasOrigen() {

        try {

            List<Cuenta> cuentas =
                    cuentaService.buscarCuentaPorUsuario(
                            usuario.getIdUsuario()
                    );

            cmbCuentaOrigen.getItems().clear();
            cmbCuentaOrigen.getItems().addAll(cuentas);

            configurarComboBox();

        } catch (SQLException e) {

            e.printStackTrace();
            mostrarMensaje("No se pudieron cargar tus cuentas.");
        }
    }


    //COMBOBOX

    private void configurarComboBox() {

        cmbCuentaOrigen.setConverter(
                new StringConverter<Cuenta>() {

                    @Override
                    public String toString(Cuenta cuenta) {

                        if (cuenta == null) {
                            return "";
                        }

                        String numero = cuenta.getNumeroCuenta();

                        String terminacion =
                                numero != null && numero.length() > 4
                                ? numero.substring(numero.length() - 4)
                                : numero;

                        return cuenta.getTipoCuenta()
                                + " •••• "
                                + (terminacion == null ? "----" : terminacion);
                    }

                    @Override
                    public Cuenta fromString(String texto) {
                        return null;
                    }
                }
        );
    }


    // REALIZAR TRANSFERENCIA

    @FXML
    private void continuarTransferencia() {

        //TEMPORAMENTE
        System.out.println("BOTON DE TRANSFERENCIA PRESIONADO");
        
        

        try {

            // 1. Validar usuario
            if (usuario == null) {
                mostrarMensaje("No se encontró la información del usuario.");
                return;
            }

            // 2. Validar cuenta de origen
            Cuenta cuentaOrigen = cmbCuentaOrigen.getValue();

            if (cuentaOrigen == null) {
                mostrarMensaje("Selecciona una cuenta de origen.");
                return;
            }

            // 3. Validar cuenta de destino
            String numeroDestino = txtCuentaDestino.getText().trim();

            if (numeroDestino.isEmpty()) {
                mostrarMensaje("Ingresa el número de cuenta destino.");
                return;
            }

            Cuenta cuentaDestino =
                    cuentaService.buscarCuenta(numeroDestino);

            if (cuentaDestino == null) {
                mostrarMensaje("La cuenta destino no existe.");
                return;
            }

            // 4. Validar importe
            BigDecimal cantidad;

            try {

                cantidad = new BigDecimal(
                        txtCantidad.getText().trim()
                );

            } catch (NumberFormatException e) {

                mostrarMensaje("Ingresa un importe válido.");
                return;
            }

            if (cantidad.compareTo(BigDecimal.ZERO) <= 0
                    || cantidad.scale() > 2) {

                mostrarMensaje(
                        "El importe debe ser mayor a cero y tener máximo dos decimales."
                );

                return;
            }

            // 5. Obtener concepto
            String concepto = txtConcepto.getText().trim();

            if (concepto.isEmpty()) {
                concepto = "Transferencia";
            }

            // 6. Registrar transferencia
            System.out.println("Antes de registrar la transferencia");

            transferenciaService.registrarTransferencia(
                    cuentaOrigen.getIdCuenta(),
                    cuentaDestino.getIdCuenta(),
                    usuario.getIdUsuario(),
                    cantidad,
                    concepto
            );
           
            // 7. Confirmar operación
            System.out.println("Transferencia registrada correctamente");
            mostrarExito("¡Transferencia realizada correctamente!");

            // 8. Limpiar formulario y actualizar cuentas
            limpiarFormulario();
            cargarCuentasOrigen();

        } catch (IllegalArgumentException e) {

            mostrarMensaje(e.getMessage());

        } catch (SQLException e) {

            e.printStackTrace();

            mostrarMensaje(
                    "Ocurrió un error al realizar la transferencia."
            );
        }
    }


    // LIMPIAR FORMULARIO

    private void limpiarFormulario() {

        txtCuentaDestino.clear();
        txtBeneficiario.clear();
        txtCantidad.clear();
        txtConcepto.clear();

        cmbBanco.getSelectionModel().clearSelection();
        cmbCuentaOrigen.getSelectionModel().clearSelection();
    }


    // MENSAJE DE ADVERTENCIA

    private void mostrarMensaje(String contenido) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);

        alerta.setTitle("Transferencias");
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);

        alerta.showAndWait();
    }


    // MENSAJE DE ÉXITO

    private void mostrarExito(String contenido) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        alerta.setTitle("Transferencias");
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);

        alerta.showAndWait();
    }
}
