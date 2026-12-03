
package com.ejemplo.controller;

import com.ejemplo.model.Cuenta;
import com.ejemplo.model.Deposito;
import com.ejemplo.model.Transferencia;
import com.ejemplo.model.Usuario;

import com.ejemplo.service.CuentaService;
import com.ejemplo.service.DepositoService;
import com.ejemplo.service.TransferenciaService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class MovimientosController {

    private final CuentaService cuentaService = new CuentaService();
    private final DepositoService depositoService = new DepositoService();
    private final TransferenciaService transferenciaService =
            new TransferenciaService();

    private Usuario usuario;

    @FXML
    private Label lblDineroRecibido;

    @FXML
    private Label lblDineroEnviado;

    @FXML
    private VBox contenedorMovimientos;

    private final NumberFormat formatoMoneda =
            NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

    private final DateTimeFormatter formatoFecha =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy · HH:mm",
                    new Locale("es", "MX")
            );

    // Recibe al usuario que inició sesión
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;

        if (usuario == null) {
            mostrarMensaje("No se recibió información del usuario.");
            return;
        }

        cargarMovimientos();
    }

    // Consulta los movimientos de todas las cuentas del usuario
    private void cargarMovimientos() {

        try {
            List<Cuenta> cuentas =
                    cuentaService.buscarCuentaPorUsuario(
                            usuario.getIdUsuario()
                    );

            Set<Integer> idsCuentas = new HashSet<>();
            Map<Integer, Cuenta> cuentasPorId = new HashMap<>();

            for (Cuenta cuenta : cuentas) {
                idsCuentas.add(cuenta.getIdCuenta());
                cuentasPorId.put(cuenta.getIdCuenta(), cuenta);
            }

            List<MovimientoVista> movimientos = new ArrayList<>();

            Map<Integer, Transferencia> transferenciasUnicas =
                    new HashMap<>();

            BigDecimal dineroRecibido = BigDecimal.ZERO;
            BigDecimal dineroEnviado = BigDecimal.ZERO;

            YearMonth mesActual = YearMonth.now();

            // Consultar depósitos y transferencias por cuenta
            for (Cuenta cuenta : cuentas) {

                int idCuenta = cuenta.getIdCuenta();

                // DEPÓSITOS
                List<Deposito> depositos =
                        depositoService.buscarDepositosPorCuenta(idCuenta);

                for (Deposito deposito : depositos) {

                    BigDecimal cantidad = deposito.getCantidad();

                    if (cantidad == null) {
                        continue;
                    }

                    LocalDateTime fecha = deposito.getFecha();

                    if (fecha != null &&
                            YearMonth.from(fecha).equals(mesActual)) {
                        dineroRecibido = dineroRecibido.add(cantidad);
                    }

                    String descripcion = deposito.getDescripcion();

                    if (descripcion == null || descripcion.isBlank()) {
                        descripcion = "Depósito recibido";
                    }

                    movimientos.add(new MovimientoVista(
                            fecha,
                            descripcion,
                            "Cuenta •••• " +
                                    obtenerUltimosDigitos(
                                            cuenta.getNumeroCuenta()
                                    ),
                            cantidad,
                            true
                    ));
                }

                // TRANSFERENCIAS
                List<Transferencia> transferencias =
                        transferenciaService.buscarTransferenciasPorCuenta(
                                idCuenta
                        );

                for (Transferencia transferencia : transferencias) {
                    transferenciasUnicas.putIfAbsent(
                            transferencia.getIdTransferencia(),
                            transferencia
                    );
                }
            }

            // Clasificar cada transferencia una sola vez
            for (Transferencia transferencia :
                    transferenciasUnicas.values()) {

                int idOrigen = transferencia.getIdCuentaOrigen();
                int idDestino = transferencia.getIdCuentaDestino();

                boolean esCuentaPropiaOrigen =
                        idsCuentas.contains(idOrigen);

                boolean esCuentaPropiaDestino =
                        idsCuentas.contains(idDestino);

                BigDecimal cantidad = transferencia.getCantidad();

                if (cantidad == null) {
                    continue;
                }

                LocalDateTime fecha = transferencia.getFecha();

                String titulo;
                String detalle;
                boolean positiva;

                if (esCuentaPropiaOrigen && esCuentaPropiaDestino) {

                    titulo = "Transferencia entre tus cuentas";
                    positiva = false;

                    detalle = "Cuenta •••• " +
                            obtenerUltimosDigitos(
                                    obtenerNumeroCuenta(
                                            cuentasPorId, idOrigen
                                    )
                            ) +
                            " → Cuenta •••• " +
                            obtenerUltimosDigitos(
                                    obtenerNumeroCuenta(
                                            cuentasPorId, idDestino
                                    )
                            );

                } else if (esCuentaPropiaOrigen) {

                    titulo = "Transferencia enviada";
                    positiva = false;

                    detalle = "Cuenta destino •••• " +
                            obtenerUltimosDigitos(
                                    obtenerNumeroCuenta(
                                            cuentasPorId, idDestino
                                    )
                            );

                    if (fecha != null &&
                            YearMonth.from(fecha).equals(mesActual)) {
                        dineroEnviado = dineroEnviado.add(cantidad);
                    }

                } else if (esCuentaPropiaDestino) {

                    titulo = "Transferencia recibida";
                    positiva = true;

                    detalle = "Cuenta origen •••• " +
                            obtenerUltimosDigitos(
                                    obtenerNumeroCuenta(
                                            cuentasPorId, idOrigen
                                    )
                            );

                    if (fecha != null &&
                            YearMonth.from(fecha).equals(mesActual)) {
                        dineroRecibido = dineroRecibido.add(cantidad);
                    }

                } else {
                    continue;
                }

                movimientos.add(new MovimientoVista(
                        fecha,
                        titulo,
                        detalle,
                        cantidad,
                        positiva
                ));
            }

            // Actualizar resumen
            lblDineroRecibido.setText(
                    formatoMoneda.format(dineroRecibido)
            );

            lblDineroEnviado.setText(
                    formatoMoneda.format(dineroEnviado)
            );

            // Ordenar del movimiento más reciente al más antiguo
            movimientos.sort(
                    Comparator.comparing(
                            MovimientoVista::getFecha,
                            Comparator.nullsLast(
                                    Comparator.reverseOrder()
                            )
                    )
            );

            mostrarMovimientos(movimientos);

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarMensaje(
                    "No se pudieron consultar los movimientos bancarios."
            );
        }
    }

    // Construye visualmente cada movimiento
    private void mostrarMovimientos(
            List<MovimientoVista> movimientos) {

        contenedorMovimientos.getChildren().clear();

        if (movimientos.isEmpty()) {
            contenedorMovimientos.getChildren().add(
                    new Label("Todavía no tienes movimientos registrados.")
            );
            return;
        }

        for (MovimientoVista movimiento : movimientos) {

            HBox fila = new HBox(12);
            fila.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

            Label simbolo = new Label(
                    movimiento.isPositiva() ? "+" : "−"
            );

            simbolo.setStyle(
                    movimiento.isPositiva()
                            ? "-fx-background-color: #E4F3E9;" +
                              "-fx-text-fill: #23834E;" +
                              "-fx-font-size: 22px;" +
                              "-fx-padding: 7 13;" +
                              "-fx-background-radius: 30;"
                            : "-fx-background-color: #F9E9E9;" +
                              "-fx-text-fill: #B44D4D;" +
                              "-fx-font-size: 22px;" +
                              "-fx-padding: 7 13;" +
                              "-fx-background-radius: 30;"
            );

            VBox informacion = new VBox(4);

            Label titulo = new Label(movimiento.getTitulo());
            titulo.setStyle("-fx-font-weight: bold;");

            String fechaTexto = movimiento.getFecha() == null
                    ? "Fecha no disponible"
                    : movimiento.getFecha().format(formatoFecha);

            Label detalle = new Label(
                    fechaTexto + " · " + movimiento.getDetalle()
            );

            detalle.setStyle(
                    "-fx-text-fill: #8994A3; -fx-font-size: 11px;"
            );

            informacion.getChildren().addAll(titulo, detalle);

            Region espacio = new Region();
            HBox.setHgrow(espacio, javafx.scene.layout.Priority.ALWAYS);

            String importe = formatoMoneda.format(
                    movimiento.getCantidad()
            );

            Label cantidad = new Label(
                    (movimiento.isPositiva() ? "+ " : "− ") + importe
            );

            cantidad.setStyle(
                    movimiento.isPositiva()
                            ? "-fx-text-fill: #23834E; -fx-font-weight: bold;"
                            : "-fx-text-fill: #B44D4D; -fx-font-weight: bold;"
            );

            fila.getChildren().addAll(
                    simbolo, informacion, espacio, cantidad
            );

            contenedorMovimientos.getChildren().addAll(
                    fila, new javafx.scene.control.Separator()
            );
        }
    }

    private String obtenerNumeroCuenta(
            Map<Integer, Cuenta> cuentas,
            int idCuenta) {

        Cuenta cuenta = cuentas.get(idCuenta);

        return cuenta == null ? null : cuenta.getNumeroCuenta();
    }

    private String obtenerUltimosDigitos(String numero) {

        if (numero == null || numero.length() <= 4) {
            return numero == null ? "----" : numero;
        }

        return numero.substring(numero.length() - 4);
    }

    private void mostrarMensaje(String contenido) {

        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle("Movimientos");
        alerta.setHeaderText(null);
        alerta.setContentText(contenido);
        alerta.showAndWait();
    }

    // Representa un movimiento listo para mostrarse en pantalla
    private static class MovimientoVista {

        private final LocalDateTime fecha;
        private final String titulo;
        private final String detalle;
        private final BigDecimal cantidad;
        private final boolean positiva;

        public MovimientoVista(
                LocalDateTime fecha,
                String titulo,
                String detalle,
                BigDecimal cantidad,
                boolean positiva) {

            this.fecha = fecha;
            this.titulo = titulo;
            this.detalle = detalle;
            this.cantidad = cantidad;
            this.positiva = positiva;
        }

        public LocalDateTime getFecha() {
            return fecha;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getDetalle() {
            return detalle;
        }

        public BigDecimal getCantidad() {
            return cantidad;
        }

        public boolean isPositiva() {
            return positiva;
        }
    }
}

