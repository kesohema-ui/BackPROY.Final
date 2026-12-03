
package com.ejemplo;

import com.ejemplo.dao.TransferenciaDAO;
import com.ejemplo.model.Transferencia;

import java.sql.SQLException;
import java.util.List;

public class PruebaConexion {

    public static void main(String[] args) {

        TransferenciaDAO transferenciaDAO = new TransferenciaDAO();

        try {

            // ID de la cuenta 100001
            List<Transferencia> movimientos =
                    transferenciaDAO.buscarPorCuenta(1);

            System.out.println("HISTORIAL DE TRANSFERENCIAS");
            System.out.println("--------------------------------");

            if (movimientos.isEmpty()) {

                System.out.println("No hay transferencias registradas.");

            } else {

                for (Transferencia transferencia : movimientos) {

                    System.out.println(
                            "ID: " + transferencia.getIdTransferencia()
                    );

                    System.out.println(
                            "Origen: " + transferencia.getIdCuentaOrigen()
                    );

                    System.out.println(
                            "Destino: " + transferencia.getIdCuentaDestino()
                    );

                    System.out.println(
                            "Cantidad: $" + transferencia.getCantidad()
                    );

                    System.out.println(
                            "Descripción: " + transferencia.getDescripcion()
                    );

                    System.out.println("--------------------------------");
                }
            }

        } catch (SQLException e) {

            System.out.println("Error al consultar movimientos:");
            e.printStackTrace();
        }
    }
}

