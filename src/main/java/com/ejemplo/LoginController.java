package com.ejemplo;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private TextField txtCorreo;

    @FXML
    private PasswordField txtPassword;

    
    @FXML
    public void iniciarSesion() {

     String correo = txtCorreo.getText().trim();
        String password = txtPassword.getText();

        if (correo.equals("sophia@gmail.com") && password.equals("mhsk2007")) {

            try {

                FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/Dashboard.fxml")
                );

                Parent root = loader.load();

                Scene scene = new Scene(root, 1100, 750);
                scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm()
                );

                Stage stage = (Stage) txtCorreo.getScene().getWindow();

                stage.setScene(scene);
                stage.setTitle("Sophia Bank");
                stage.centerOnScreen();

            } catch (Exception e) {

                e.printStackTrace();    
                Alert mensaje = new Alert(Alert.AlertType.ERROR);
                mensaje.setTitle("Error");
                mensaje.setHeaderText("No se pudo abrir el Dashboard");
                mensaje.setContentText(e.getMessage());
                mensaje.showAndWait();

            }

            } else {

                Alert mensaje = new Alert(Alert.AlertType.ERROR);
                mensaje.setTitle("Error");
                mensaje.setHeaderText("Datos incorrectos");
                mensaje.setContentText("Verifica tu correo y contraseña.");
             mensaje.showAndWait();

            }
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

            Alert mensaje = new Alert(Alert.AlertType.ERROR);
            mensaje.setTitle("Error");
            mensaje.setHeaderText("No se pudo abrir el Registro");
            mensaje.setContentText(e.getMessage());
            mensaje.showAndWait();
        }
    }
}


    

    



