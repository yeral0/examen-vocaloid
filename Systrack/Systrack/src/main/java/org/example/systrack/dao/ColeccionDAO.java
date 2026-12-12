package org.example.systrack.dao;

import org.example.systrack.bbdd.ConexionBD;
import org.example.systrack.bbdd.PersistenciaException;
import org.example.systrack.model.Coleccion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ColeccionDAO {

    // guarda la coleccion y devuelve el id que genero MySQL
    public int guardar(Coleccion coleccion) {

        String query = "INSERT INTO coleccion (nombre, descripcion, categoria) VALUES (?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, coleccion.getNombre());
            ps.setString(2, coleccion.getDescripcion());
            ps.setString(3, coleccion.getCategoria());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la colección", e);
        }
    }

    // lista todas las colecciones
    public List<Coleccion> listar() {

        List<Coleccion> colecciones = new ArrayList<>();
        String query = "SELECT * FROM coleccion ORDER BY nombre";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                colecciones.add(new Coleccion(
                        rs.getInt("id_coleccion"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getString("categoria")
                ));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las colecciones", e);
        }

        return colecciones;
    }
}
