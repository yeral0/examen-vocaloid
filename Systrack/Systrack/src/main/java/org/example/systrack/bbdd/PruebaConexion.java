package org.example.systrack.bbdd;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            System.out.println("Conexion a la base de datos establecida correctamente!");
        } catch (PersistenciaException | SQLException e) {
            System.out.println("Error de conexion: " + e.getMessage());
        }
    }

}
