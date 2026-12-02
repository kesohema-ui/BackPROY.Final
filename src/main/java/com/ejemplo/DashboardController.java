
package com.ejemplo;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ScrollPane;
import javafx.stage.Stage;

public class DashboardController {

    @FXML
    private ScrollPane contenedorCentral;

    @FXML 
    private void initialize() {
        cargarPestaña("/Inicio.fxml");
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
