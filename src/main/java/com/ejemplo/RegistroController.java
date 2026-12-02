
package com.ejemplo;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Button;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;

public class RegistroController {

    @FXML
    private Button btnReturn;

    @FXML
    private TextField txtNombre;
    

    @FXML
    private TextField txtCorreo;

    @FXML
    private TextField txtTelefono;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private PasswordField txtConfirmarPassword;

    @FXML
    private Button btnSave;

    
@FXML
public void btnReturn() {
    
    try {

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/Login.fxml")
        );

        Parent root = loader.load();

        Scene scene = new Scene(root, 1100, 750);
        scene.getStylesheets().add(
            getClass().getResource("/styles.css").toExternalForm()
        );

        Stage stage = (Stage) btnReturn.getScene().getWindow();

        stage.setScene(scene);
        stage.show();

    } catch (Exception e) {

        e.printStackTrace();

        Alert mensaje = new Alert(Alert.AlertType.ERROR);
        mensaje.setTitle("Error");
        mensaje.setHeaderText("No pudo abrir volver a inicio");
        mensaje.setContentText(e.getMessage());
        mensaje.showAndWait();
    }
}


    @FXML
    public void registrarUsuario() {

        btnSave.setDisable(true);

        Alert notification = new Alert(Alert.AlertType.ERROR);

        // Validar Nombre
        String name = txtNombre.getText().toLowerCase().trim();
        String validate = "^[a-z]+$";

        if (name.length() < 3 || name.length() > 20
                || !name.matches(validate)) {

            notification.setTitle("Error");
            notification.setContentText(
                "El nombre que ingresaste es invalido. Debe tener entre 3 y 20 caracteres."
            );
            notification.showAndWait();
            btnSave.setDisable(false);
            return;
        }

        // Validar Correo
        String Email = txtCorreo.getText().trim();
        String validateEmail =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+\\.(com|mx)$";

        if (!Email.matches(validateEmail)) {

            notification.setTitle("Error");
            notification.setContentText(
                "El correo electronico es invalido."
            );
            notification.showAndWait();
            btnSave.setDisable(false);
            return;
        }

        // Validar Telefono
        String Telefono = txtTelefono.getText().trim();
        String validateTelefono = "[0-9]{10}";

        if (!Telefono.matches(validateTelefono)) {

            notification.setTitle("Error");
            notification.setContentText(
                "Numero Invalido. Debe tener 10 digitos."
            );
            notification.showAndWait();
            btnSave.setDisable(false);
            return;
        }

        // Validar Contraseña
        String password = txtPassword.getText();
        String password2 = txtConfirmarPassword.getText();

        String regesPassword =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

        if (!password.matches(regesPassword)) {

            notification.setTitle("Contraseña Invalida");
            notification.setContentText("Tu contraseña debe cumplir con los siguientes requisitos:\n\n"
                + "• Mínimo 8 caracteres.\n"
                + "• Al menos una letra mayúscula (A-Z).\n"
                + "• Al menos una letra minúscula (a-z).\n"
                + "• Al menos un número (0-9).\n"
                + "• Al menos un carácter especial (@$!%*?&)."
            );
               
            notification.showAndWait();
            btnSave.setDisable(false);
            return;
        }

        if (!password.equals(password2)) {

            notification.setTitle("Error");
            notification.setContentText(
                "Las contraseñas no coinciden."
            );
            notification.showAndWait();
            btnSave.setDisable(false);
            return;
        }

        // Registro validado
        Alert success = new Alert(Alert.AlertType.INFORMATION);
        success.setTitle("Registro correcto");
        success.setHeaderText(null);
        success.setContentText(
            "Los datos fueron validados correctamente. Todavía falta guardarlos en MySQL."
        );
        success.showAndWait();

        btnSave.setDisable(false);
    }
}
