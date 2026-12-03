package com.ejemplo.controller;

import com.ejemplo.model.Usuario;
import com.ejemplo.service.UsuarioService;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class RegistroController {

    private final UsuarioService usuarioService =
            new UsuarioService();

    @FXML
    private Button btnReturn;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtApellido;

    @FXML
    private TextField txtCorreo;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtDireccion;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private PasswordField txtConfirmarPassword;

    @FXML
    private Button btnSave;

    // Regresar al Login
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

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se pudo regresar al inicio.",
                    e.getMessage()
            );
        }
    }

    // Registrar usuario
    @FXML
    public void registrarUsuario() {

        btnSave.setDisable(true);

        try {

            // Obtener datos del formulario
            String nombre = txtNombre.getText().trim();
            String apellido = txtApellido.getText().trim();
            String correo = txtCorreo.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String direccion = txtDireccion.getText().trim();

            String password = txtPassword.getText();
            String password2 = txtConfirmarPassword.getText();

            // Validar nombre y apellido
            String validarNombre = "^[\\p{L} ]{3,50}$";

            if (!nombre.matches(validarNombre)
                    || !apellido.matches(validarNombre)) {

                throw new IllegalArgumentException(
                        "El nombre y apellido deben tener entre 3 y 50 caracteres."
                );
            }

            // Validar correo
            String validarCorreo =
                    "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

            if (!correo.matches(validarCorreo)) {

                throw new IllegalArgumentException(
                        "El correo electrónico es inválido."
                );
            }

            // Validar teléfono
            if (!telefono.matches("[0-9]{10}")) {

                throw new IllegalArgumentException(
                        "El teléfono debe contener exactamente 10 dígitos."
                );
            }

            // Validar dirección
            if (direccion.isBlank() || direccion.length() > 150) {

                throw new IllegalArgumentException(
                        "La dirección es obligatoria y no debe superar los 150 caracteres."
                );
            }

            // Validar contraseña
            String validarPassword =
                    "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

            if (!password.matches(validarPassword)) {

                throw new IllegalArgumentException(
                        "La contraseña debe tener mínimo 8 caracteres, " +
                        "una mayúscula, una minúscula, un número y un carácter especial."
                );
            }

            // Confirmar contraseña
            if (!password.equals(password2)) {

                throw new IllegalArgumentException(
                        "Las contraseñas no coinciden."
                );
            }

            // Crear objeto Usuario
            Usuario usuario = new Usuario(
                    nombre,
                    apellido,
                    correo,
                    telefono,
                    direccion,
                    password
            );

            // Guardar mediante el Service
            usuarioService.registrarUsuario(usuario);

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Registro correcto",
                    "¡Tu cuenta fue creada!",
                    "Tus datos se guardaron correctamente en el sistema."
            );

            // Limpiar formulario
            txtNombre.clear();
            txtApellido.clear();
            txtCorreo.clear();
            txtTelefono.clear();
            txtDireccion.clear();
            txtPassword.clear();
            txtConfirmarPassword.clear();

        } catch (IllegalArgumentException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Datos inválidos",
                    "No se pudo completar el registro.",
                    e.getMessage()
            );

        } catch (SQLException e) {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    "No se pudo guardar el usuario.",
                    "Verifica que el correo y teléfono no estén registrados. " +
                    "Detalle: " + e.getMessage()
            );

        } finally {

            btnSave.setDisable(false);
        }
    }

    // Mostrar alertas
    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String encabezado,
            String contenido) {

        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(encabezado);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }
}
