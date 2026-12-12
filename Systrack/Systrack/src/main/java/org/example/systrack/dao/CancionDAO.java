package org.example.systrack.dao;

import org.example.systrack.bbdd.ConexionBD;
import org.example.systrack.bbdd.PersistenciaException;
import org.example.systrack.model.Cancion;
import org.example.systrack.model.CancionOriginal;
import org.example.systrack.model.Coleccion;
import org.example.systrack.model.CoverRemix;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class CancionDAO {

    // consulta base: la cancion junto con los datos de su coleccion
    private static final String SELECT_BASE =
            "SELECT c.*, col.nombre AS col_nombre, col.descripcion AS col_descripcion, " +
            "col.categoria AS col_categoria " +
            "FROM cancion c INNER JOIN coleccion col ON c.id_coleccion = col.id_coleccion ";

    // metodo para guardar canciones en la bbdd
    public void guardar(Cancion cancion) {

        String query = "INSERT INTO cancion (codigo, titulo, anio, duracion, puntuacion, favorito, " +
                "estado, tipo, bpm, plataforma, creador, tipo_version, id_coleccion) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setInt(1, cancion.getCodigo());
            ps.setString(2, cancion.getTitulo());
            ps.setInt(3, cancion.getAnio());
            ps.setInt(4, cancion.getDuracion());
            ps.setInt(5, cancion.getPuntuacion());
            ps.setString(6, cancion.getFavorito());
            ps.setString(7, cancion.getEstado());
            ps.setString(8, cancion.getTipo());
            rellenarDatosPropios(ps, cancion, 9);
            ps.setInt(13, cancion.getColeccion().getIdColeccion());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar la canción", e);
        }
    }

    // pone en el statement los datos propios de cada tipo (posiciones 9 a 12)
    private void rellenarDatosPropios(PreparedStatement ps, Cancion cancion, int pos) throws SQLException {

        if (cancion instanceof CancionOriginal) {
            CancionOriginal original = (CancionOriginal) cancion;
            ps.setInt(pos, original.getBpm());
            ps.setString(pos + 1, original.getPlataforma());
            ps.setNull(pos + 2, Types.VARCHAR);
            ps.setNull(pos + 3, Types.VARCHAR);
        } else {
            CoverRemix cover = (CoverRemix) cancion;
            ps.setNull(pos, Types.INTEGER);
            ps.setNull(pos + 1, Types.VARCHAR);
            ps.setString(pos + 2, cover.getCreador());
            ps.setString(pos + 3, cover.getTipoVersion());
        }
    }

    // metodo para listar las canciones
    public List<Cancion> listar() {

        List<Cancion> canciones = new ArrayList<>();
        String query = SELECT_BASE + "ORDER BY c.codigo";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                canciones.add(armarCancion(rs));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las canciones", e);
        }

        return canciones;
    }

    // crea el objeto correcto segun el tipo guardado
    private Cancion armarCancion(ResultSet rs) throws SQLException {

        Coleccion coleccion = new Coleccion(
                rs.getInt("id_coleccion"),
                rs.getString("col_nombre"),
                rs.getString("col_descripcion"),
                rs.getString("col_categoria")
        );

        if (rs.getString("tipo").equals("Original")) {
            return new CancionOriginal(
                    rs.getInt("codigo"), rs.getString("titulo"), rs.getInt("anio"),
                    rs.getInt("duracion"), rs.getInt("puntuacion"), rs.getString("favorito"),
                    rs.getString("estado"), coleccion,
                    rs.getInt("bpm"), rs.getString("plataforma")
            );
        }

        return new CoverRemix(
                rs.getInt("codigo"), rs.getString("titulo"), rs.getInt("anio"),
                rs.getInt("duracion"), rs.getInt("puntuacion"), rs.getString("favorito"),
                rs.getString("estado"), coleccion,
                rs.getString("creador"), rs.getString("tipo_version")
        );
    }

    // metodo para saber si ya existe un codigo
    public boolean existe(int codigo) {

        String query = "SELECT codigo FROM cancion WHERE codigo=?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setInt(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar la canción", e);
        }
    }

    // metodo para modificar (el codigo y el tipo no se modifican)
    public boolean modificar(Cancion cancion) {

        String query = "UPDATE cancion SET titulo=?, anio=?, duracion=?, puntuacion=?, favorito=?, " +
                "estado=?, bpm=?, plataforma=?, creador=?, tipo_version=?, id_coleccion=? " +
                "WHERE codigo=?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, cancion.getTitulo());
            ps.setInt(2, cancion.getAnio());
            ps.setInt(3, cancion.getDuracion());
            ps.setInt(4, cancion.getPuntuacion());
            ps.setString(5, cancion.getFavorito());
            ps.setString(6, cancion.getEstado());
            rellenarDatosPropios(ps, cancion, 7);
            ps.setInt(11, cancion.getColeccion().getIdColeccion());
            ps.setInt(12, cancion.getCodigo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al modificar la canción", e);
        }
    }

    // metodo para eliminar
    public boolean eliminar(int codigo) {

        String query = "DELETE FROM cancion WHERE codigo=?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setInt(1, codigo);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la canción", e);
        }
    }

    // cuantas canciones tiene una coleccion (para R2)
    public int contarPorColeccion(int idColeccion) {

        String query = "SELECT COUNT(*) FROM cancion WHERE id_coleccion=?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setInt(1, idColeccion);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las canciones de la colección", e);
        }
    }

    // cuantas canciones de un tipo no estan archivadas (para R3)
    public int contarActivasPorTipo(String tipo) {

        String query = "SELECT COUNT(*) FROM cancion WHERE tipo=? AND estado <> 'Archivada'";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, tipo);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar las canciones del tipo", e);
        }
    }
}
