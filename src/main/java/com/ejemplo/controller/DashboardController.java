package com.ejemplo.controller;

import com.ejemplo.model.Usuario;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;

public class DashboardController {

    private Usuario usuario;

    @FXML
    private ScrollPane contenedorCentral;

    @FXML
    private Label lblNombreUsuario;

    @FXML
    private Label lblTipoUsuario;

    public void setUsuario(Usuario usuario) {

        this.usuario = usuario;

        if (usuario != null) {

            lblNombreUsuario.setText(
                usuario.getNombre() + " " + usuario.getApellido()
            );

            lblTipoUsuario.setText("Cliente");

            cargarPestaña("/Inicio.fxml");
        }
    }

    @FXML
    private void btnInicio() {
        cargarPestaña("/Inicio.fxml");
    }

    @FXML
    private void btnMisCuentas() {
        cargarPestaña("/Cuentas.fxml");
    }

    @FXML
    private void btnMisTarjetas() {
        cargarPestaña("/Tarjetas.fxml");
    }

    @FXML
    private void btnTransferencias() {
        cargarPestaña("/Transferencias.fxml");
    }

    @FXML
    private void btnMovimientos() {
        cargarPestaña("/Movimientos.fxml");
    }

    @FXML
    private void btnDepositos() {
        cargarPestaña("/Depositos.fxml");
    }

    private void cargarPestaña(String ruta) {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(ruta)
            );

            Parent root = loader.load();

            if (ruta.equals("/Inicio.fxml")) {

                InicioController inicioController =
                    loader.getController();

                inicioController.setUsuario(usuario);
            }

            if (ruta.equals("/Cuentas.fxml")) {

                CuentaController cuentaController =
                loader.getController();

                cuentaController.setUsuario(usuario);
            }

            if (ruta.equals("/Movimientos.fxml")) {

                MovimientosController movimientosController =
                    loader.getController();

                movimientosController.setUsuario(usuario);
            }

            if (ruta.equals("/Depositos.fxml")) {

                DepositoController depositoController = loader.getController();
                depositoController.setUsuario(usuario);
            }

            if (ruta.equals("/Transferencias.fxml")) {

                TransferenciaController transferenciaController =
                    loader.getController();

                transferenciaController.setUsuario(usuario);
            }

            
            if (ruta.equals("/Tarjetas.fxml")) {

                TarjetaController tarjetaController =
                    loader.getController();

                tarjetaController.setUsuario(usuario);
            }

            contenedorCentral.setContent(root);

        } catch (Exception e) {

            e.printStackTrace();

            Alert mensaje = new Alert(Alert.AlertType.ERROR);
            mensaje.setTitle("Error");
            mensaje.setHeaderText("No se pudo abrir la pantalla");
            mensaje.setContentText(e.getMessage());
            mensaje.showAndWait();
        }
    }

    @FXML
    private void btnCerrarSesion() {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/Login.fxml")
            );

            Parent root = loader.load();

            Scene scene = new Scene(root, 1100, 750);

            scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm()
            );

            Stage stage = (Stage) contenedorCentral
                .getScene().getWindow();

            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
