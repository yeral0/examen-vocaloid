package org.example.systrack.bbdd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // constantes (cambia USER y PASSWORD segun tu MySQL)
    private static final String URL = "jdbc:mysql://localhost:3306/systrack";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private ConexionBD() {
        // para no crear objetos
    }

    // metodo para conectarme a la bbdd
    public static Connection obtenerConexion() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }
    }
}
