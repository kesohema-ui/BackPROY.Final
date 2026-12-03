package com.ejemplo.controller;

import com.ejemplo.model.Usuario;
import com.ejemplo.model.Tarjeta;
import com.ejemplo.service.TarjetaService;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.List;

public class TarjetaController {

    private final TarjetaService tarjetaService =
            new TarjetaService();

    private Usuario usuario;

    @FXML
    private FlowPane contenedorTarjetas;

    @FXML
    private Label lblSinTarjetas;

    // Recibir usuario desde Dashboard
    public void setUsuario(Usuario usuario) {

        this.usuario = usuario;

        if (usuario == null) {
            mostrarSinTarjetas();
            return;
        }

        cargarTarjetas();
    }

    // Cargar tarjetas del usuario
    private void cargarTarjetas() {

        try {

            List<Tarjeta> tarjetas =
                    tarjetaService.buscarTarjetasPorUsuario(
                            usuario.getIdUsuario()
                    );

            contenedorTarjetas.getChildren().clear();

            if (tarjetas.isEmpty()) {
                mostrarSinTarjetas();
                return;
            }

            lblSinTarjetas.setVisible(false);
            lblSinTarjetas.setManaged(false);

            for (Tarjeta tarjeta : tarjetas) {
                contenedorTarjetas.getChildren().add(
                        crearTarjeta(tarjeta)
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            lblSinTarjetas.setText(
                    "No se pudieron cargar tus tarjetas."
            );

            mostrarSinTarjetas();
        }
    }

    // Solicitar tarjeta de débito
    @FXML
    private void solicitarTarjeta() {

        if (usuario == null) {

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error",
                    "No se encontró la información del usuario."
            );

            return;
        }

        try {

            Tarjeta tarjeta =
                    tarjetaService.solicitarTarjeta(
                            usuario.getIdUsuario()
                    );

            mostrarAlerta(
                    Alert.AlertType.INFORMATION,
                    "Tarjeta creada",
                    "¡Tu tarjeta de débito fue creada correctamente!\n\n"
                    + "Terminación: "
                    + tarjeta.getNumeroTarjeta().substring(12)
            );

            // Actualizar tarjetas en pantalla
            cargarTarjetas();

        } catch (IllegalArgumentException e) {

            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "No se pudo solicitar",
                    e.getMessage()
            );

        } catch (SQLException e) {

            e.printStackTrace();

            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    "No se pudo registrar tu tarjeta."
            );
        }
    }

    // Crear representación visual de la tarjeta
    private VBox crearTarjeta(Tarjeta tarjeta) {

        VBox tarjetaVisual = new VBox(15);

        tarjetaVisual.setPrefSize(330, 205);

        String color = tarjeta.getTipoTarjeta().equals("DEBITO")
                ? "linear-gradient(to bottom right, #142B49, #315D87)"
                : "linear-gradient(to bottom right, #303B4B, #65758A)";

        tarjetaVisual.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-background-radius: 18;" +
                "-fx-padding: 22;"
        );

        Label nombreBanco = new Label("SISTEMA BANCARIO");

        nombreBanco.setStyle(
                "-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;"
        );

        String numero = tarjeta.getNumeroTarjeta();
        String terminacion = numero.substring(numero.length() - 4);

        Label numeroTarjeta = new Label(
                "••••  ••••  ••••  " + terminacion
        );

        numeroTarjeta.setStyle(
                "-fx-text-fill: white; -fx-font-size: 17px;"
        );

        Label tipo = new Label(tarjeta.getTipoTarjeta());

        tipo.setStyle(
                "-fx-text-fill: white; -fx-font-size: 15px;"
        );

        Label estado = new Label(tarjeta.getEstado());

        estado.setStyle(
                "-fx-text-fill: #D8E5F2; -fx-font-weight: bold;"
        );

        Label vencimiento = new Label(
                "Vence: " + tarjeta.getFechaVencimiento()
        );

        vencimiento.setStyle(
                "-fx-text-fill: white; -fx-font-size: 11px;"
        );

        tarjetaVisual.getChildren().addAll(
                nombreBanco,
                numeroTarjeta,
                tipo,
                estado,
                vencimiento
        );

        return tarjetaVisual;
    }

    // Mostrar mensaje cuando no existen tarjetas
    private void mostrarSinTarjetas() {

        contenedorTarjetas.getChildren().clear();

        lblSinTarjetas.setText(
                "Todavía no tienes tarjetas. ¡Solicita la tuya!"
        );

        lblSinTarjetas.setVisible(true);
        lblSinTarjetas.setManaged(true);
    }

    // Mostrar alertas
    private void mostrarAlerta(
            Alert.AlertType tipo,
            String titulo,
            String mensaje
    ) {

        Alert alerta = new Alert(tipo);

        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        alerta.showAndWait();
    }
}
