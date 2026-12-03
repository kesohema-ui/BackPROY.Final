package com.ejemplo.controller;

import com.ejemplo.model.Cuenta;
import com.ejemplo.model.Deposito;
import com.ejemplo.model.Usuario;
import com.ejemplo.service.CuentaService;
import com.ejemplo.service.DepositoService;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DepositoController {

    private final CuentaService cuentaService = new CuentaService();
    private final DepositoService depositoService = new DepositoService();

    private Usuario usuario;

    @FXML private ComboBox<Cuenta> cmbCuentaDestino;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<String> cmbMetodo;
    @FXML private TextField txtReferencia;
    @FXML private VBox contenedorDepositos;

    // RECIBIR USUARIO
    public void setUsuario(Usuario usuario) {

        this.usuario = usuario;

        if (usuario == null) {
            return;
        }

        cmbMetodo.getItems().setAll("Efectivo","Transferencia","Cheque");

        configurarSelectorCuentas();
        cargarCuentas();
        cargarDepositos();
    }

    // CONFIGURAR CÓMO SE MUESTRAN LAS CUENTAS
    private void configurarSelectorCuentas() {

        cmbCuentaDestino.setConverter(new StringConverter<>() {

            @Override
            public String toString(Cuenta cuenta) {

                if (cuenta == null) {
                    return "";
                }

                String numero = cuenta.getNumeroCuenta();
                String ultimosDigitos = numero.length() >= 4
                        ? numero.substring(numero.length() - 4)
                        : numero;

                return cuenta.getTipoCuenta()
                        + " •••• "
                        + ultimosDigitos;
            }

            @Override
            public Cuenta fromString(String texto) {
                return null;
            }
        });
    }

    // CARGAR CUENTAS DEL USUARIO
    private void cargarCuentas() {

        try {

            List<Cuenta> cuentas =
                    cuentaService.buscarCuentaPorUsuario(
                            usuario.getIdUsuario()
                    );

            cmbCuentaDestino.getItems().setAll(cuentas);

            if (!cuentas.isEmpty()) {
                cmbCuentaDestino.getSelectionModel().selectFirst();
            }

        } catch (SQLException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudieron cargar las cuentas.",
                    e.getMessage()
            );
        }
    }

    // REGISTRAR DEPÓSITO
    @FXML
    private void registrarDeposito() {

        try {

            Cuenta cuentaSeleccionada =
                    cmbCuentaDestino.getValue();

            if (cuentaSeleccionada == null) {
                throw new IllegalArgumentException(
                        "Selecciona una cuenta de destino."
                );
            }

            String importe = txtCantidad.getText().trim();

            if (importe.isEmpty()) {
                throw new IllegalArgumentException(
                        "Introduce el importe del depósito."
                );
            }

            BigDecimal cantidad = new BigDecimal(importe);

            if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "El importe debe ser mayor a cero."
                );
            }

            if (cantidad.scale() > 2) {
                throw new IllegalArgumentException(
                        "Solo se permiten dos decimales."
                );
            }

            String metodo = cmbMetodo.getValue();

            if (metodo == null || metodo.isBlank()) {
                throw new IllegalArgumentException(
                        "Selecciona un método de depósito."
                );
            }

            String referencia = txtReferencia.getText().trim();

            String descripcion = "Método: " + metodo;

            if (!referencia.isEmpty()) {
                descripcion += " | Referencia: " + referencia;
            }

            depositoService.registrarDeposito(
                    cuentaSeleccionada.getIdCuenta(),
                    usuario.getIdUsuario(),
                    cantidad,
                    descripcion
            );

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Depósito registrado",
                    "La operación se realizó correctamente.",
                    "Se agregaron MXN $" + cantidad.toPlainString()
                            + " a tu cuenta."
            );

            txtCantidad.clear();
            txtReferencia.clear();
            cmbMetodo.getSelectionModel().clearSelection();

            cargarCuentas();
            cargarDepositos();

        } catch (NumberFormatException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Importe inválido",
                    "Revisa la cantidad introducida.",
                    "Utiliza únicamente números y un punto decimal."
            );

        } catch (IllegalArgumentException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos incorrectos",
                    e.getMessage(),
                    null
            );

        } catch (SQLException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error al registrar",
                    "No se pudo completar el depósito.",
                    e.getMessage()
            );
        }
    }

    // CARGAR HISTORIAL DE DEPÓSITOS
    private void cargarDepositos() {

        try {

            contenedorDepositos.getChildren().clear();

            List<Deposito> todosLosDepositos = new ArrayList<>();

            for (Cuenta cuenta : cmbCuentaDestino.getItems()) {

                todosLosDepositos.addAll(
                        depositoService.buscarDepositosPorCuenta(
                                cuenta.getIdCuenta()
                        )
                );
            }

            todosLosDepositos.sort(
                    Comparator.comparing(
                            Deposito::getFecha,
                            Comparator.nullsLast(Comparator.reverseOrder())
                    )
            );

            if (todosLosDepositos.isEmpty()) {

                contenedorDepositos.getChildren().add(
                        new Label("Todavía no tienes depósitos registrados.")
                );

                return;
            }

            DateTimeFormatter formatoFecha =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            for (Deposito deposito : todosLosDepositos) {

                VBox fila = new VBox(5);

                Label descripcion = new Label(
                        deposito.getDescripcion()
                );

                Label cantidad = new Label(
                        "+ MXN $"
                                + deposito.getCantidad().toPlainString()
                );

                String fecha = deposito.getFecha() == null
                        ? "Fecha no disponible"
                        : deposito.getFecha().format(formatoFecha);

                Label detalle = new Label(fecha);

                fila.getChildren().addAll(
                        descripcion,
                        cantidad,
                        detalle
                );

                contenedorDepositos.getChildren().add(fila);
            }

        } catch (SQLException e) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo cargar el historial de depósitos.",
                    e.getMessage()
            );
        }
    }

    // MOSTRAR ALERTAS
    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String encabezado,
            String contenido
    ) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }
}
