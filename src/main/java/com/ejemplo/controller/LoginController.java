
package com.ejemplo.controller;

import com.ejemplo.model.Usuario;
import com.ejemplo.service.UsuarioService;

import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

public class LoginController {

    private final UsuarioService usuarioService;

    public LoginController() {
        this.usuarioService = new UsuarioService();
    }

    @FXML
    private TextField txtCorreo;

    @FXML
    private PasswordField txtPassword;

    @FXML
    public void iniciarSesion() {

        String correo = txtCorreo.getText().trim();
        String password = txtPassword.getText();

        if (correo.isBlank() || password.isBlank()) {
            mostrarMensaje(
                Alert.AlertType.WARNING,
                "Campos incompletos",
                "Ingresa tu correo y contraseña."
            );
            return;
        }

        try {

            // Buscar usuario en MySQL
            Usuario usuario = usuarioService.buscarUsuario(correo);

            // Verificar que exista y que la contraseña coincida
            if (usuario != null &&
                usuario.getContrasena().equals(password)) {

                abrirDashboard(usuario);

            } else {

                mostrarMensaje(
                    Alert.AlertType.ERROR,
                    "Acceso denegado",
                    "El correo o la contraseña son incorrectos."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            mostrarMensaje(
                Alert.AlertType.ERROR,
                "Error de conexión",
                "No se pudo consultar la base de datos."
            );

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                Alert.AlertType.ERROR,
                "Error",
                "No se pudo abrir el Dashboard."
            );
        }
    }

    private void abrirDashboard(Usuario usuario) throws Exception {

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/Dashboard.fxml")
        );

        Parent root = loader.load();

        DashboardController dashboardController = loader.getController();
        dashboardController.setUsuario(usuario);

        Scene scene = new Scene(root, 1100, 750);

        scene.getStylesheets().add(
            getClass().getResource("/styles.css").toExternalForm()
        );

        Stage stage = (Stage) txtCorreo.getScene().getWindow();

        stage.setScene(scene);
        stage.setTitle("Sophia Bank");
        stage.centerOnScreen();
    }

    @FXML
    public void abrirRegistro() {

        try {

            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/Registro.fxml")
            );

            Parent root = loader.load();

            Scene scene = new Scene(root, 800, 700);

            scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm()
            );

            Stage stage = (Stage) txtCorreo.getScene().getWindow();

            stage.setScene(scene);
            stage.setTitle("Registro de Usuario");
            stage.centerOnScreen();

        } catch (Exception e) {

            e.printStackTrace();

            mostrarMensaje(
                Alert.AlertType.ERROR,
                "Error",
                "No se pudo abrir el Registro."
            );
        }
    }

    private void mostrarMensaje(
        Alert.AlertType tipo,
        String titulo,
        String contenido
    ) {

        Alert mensaje = new Alert(tipo);
        mensaje.setTitle(titulo);
        mensaje.setHeaderText(null);
        mensaje.setContentText(contenido);
        mensaje.showAndWait();
    }
}
