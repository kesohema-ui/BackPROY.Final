package com.ejemplo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Datos de conexión
    private static final String URL =
            "jdbc:mysql://localhost:4001/SISTEMA_BANCARIO";

    private static final String USUARIO = "root";

    private static final String CONTRASENA = "mhsk2007";

    private ConexionBD() {
    }

    // Método para obtener una conexión con MySQL
    public static Connection obtenerConexion() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USUARIO,
                CONTRASENA
        );
    }
}
