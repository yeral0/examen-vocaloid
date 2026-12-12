package org.example.systrack.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.systrack.bbdd.PersistenciaException;
import org.example.systrack.dao.CancionDAO;
import org.example.systrack.dao.ColeccionDAO;
import org.example.systrack.model.*;

import java.util.List;

public class CancionFormController {

    // limites de la ficha (R2 y R3)
    private static final int MAX_POR_COLECCION = 20;
    private static final int MAX_POR_TIPO = 30;

    @FXML
    private Label lblTitulo;

    @FXML
    private TextField txtCodigo, txtTitulo, txtAnio, txtDuracion, txtBpm, txtCreador;

    @FXML
    private TextField txtNuevaNombre, txtNuevaDescripcion;

    @FXML
    private ComboBox<String> cmbTipo, cmbFavorito, cmbEstado, cmbPlataforma, cmbTipoVersion, cmbNuevaCategoria;

    @FXML
    private ComboBox<Integer> cmbPuntuacion;

    @FXML
    private ComboBox<Coleccion> cmbColeccion;

    @FXML
    private Button btnGuardar, btnCancelar, btnCrearColeccion;

    private CancionDAO dao = new CancionDAO();
    private ColeccionDAO coleccionDAO = new ColeccionDAO();

    // para saber si estamos editando y con que cancion
    private boolean modoEdicion = false;
    private Cancion cancionOriginal;

    public void initialize() {

        // Cargar comboBox
        cmbTipo.getItems().addAll("Original", "Cover/Remix");
        cmbPuntuacion.getItems().addAll(1, 2, 3, 4, 5);
        cmbFavorito.getItems().addAll(Cancion.FAVORITO);
        cmbEstado.getItems().addAll(Cancion.ESTADOS);
        cmbPlataforma.getItems().addAll(CancionOriginal.PLATAFORMAS);
        cmbTipoVersion.getItems().addAll(CoverRemix.TIPOS_VERSION);
        cmbNuevaCategoria.getItems().addAll(Coleccion.CATEGORIAS);

        // al registrar, el estado siempre parte en el primero (C6)
        cmbEstado.setValue(Cancion.ESTADOS[0]);
        cmbEstado.setDisable(true);

        cargarColecciones();

        // RF6: al elegir el tipo solo se habilitan sus datos propios
        habilitarCamposPorTipo();
        cmbTipo.setOnAction(e -> habilitarCamposPorTipo());

        // Asignar funcion a los botones
        btnCrearColeccion.setOnAction(e -> crearColeccion());
        btnGuardar.setOnAction(e -> guardarCancion());
        btnCancelar.setOnAction(e -> cerrarVentana());
    }

    // habilita solo los datos propios del tipo elegido
    private void habilitarCamposPorTipo() {

        String tipo = cmbTipo.getValue();
        boolean esOriginal = "Original".equals(tipo);
        boolean esCover = "Cover/Remix".equals(tipo);

        txtBpm.setDisable(!esOriginal);
        cmbPlataforma.setDisable(!esOriginal);
        txtCreador.setDisable(!esCover);
        cmbTipoVersion.setDisable(!esCover);

        // los datos del otro tipo se limpian
        if (!esOriginal) {
            txtBpm.clear();
            cmbPlataforma.setValue(null);
        }
        if (!esCover) {
            txtCreador.clear();
            cmbTipoVersion.setValue(null);
        }
    }

    // carga las colecciones registradas en el comboBox
    private void cargarColecciones() {
        try {
            cmbColeccion.getItems().clear();
            cmbColeccion.getItems().addAll(coleccionDAO.listar());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    // RF4: se llama desde la vista principal para editar
    public void cargarCancion(Cancion cancion) {

        modoEdicion = true;
        cancionOriginal = cancion;

        lblTitulo.setText("Editar canción");

        txtCodigo.setText(String.valueOf(cancion.getCodigo()));
        txtCodigo.setDisable(true);          // el identificador no se edita
        cmbTipo.setValue(cancion.getTipo());
        cmbTipo.setDisable(true);            // el tipo tampoco cambia
        habilitarCamposPorTipo();

        txtTitulo.setText(cancion.getTitulo());
        txtAnio.setText(String.valueOf(cancion.getAnio()));
        txtDuracion.setText(String.valueOf(cancion.getDuracion()));
        cmbPuntuacion.setValue(cancion.getPuntuacion());
        cmbFavorito.setValue(cancion.getFavorito());
        cmbEstado.setValue(cancion.getEstado());
        cmbEstado.setDisable(false);

        // seleccionar la coleccion de la cancion
        for (Coleccion c : cmbColeccion.getItems()) {
            if (c.getIdColeccion() == cancion.getColeccion().getIdColeccion()) {
                cmbColeccion.setValue(c);
            }
        }

        // datos propios segun el tipo
        if (cancion instanceof CancionOriginal) {
            CancionOriginal original = (CancionOriginal) cancion;
            txtBpm.setText(String.valueOf(original.getBpm()));
            cmbPlataforma.setValue(original.getPlataforma());
        } else {
            CoverRemix cover = (CoverRemix) cancion;
            txtCreador.setText(cover.getCreador());
            cmbTipoVersion.setValue(cover.getTipoVersion());
        }
    }

    // metodo para generar una alerta general
    private void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("Systrack");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }

    // lee un numero entero de un TextField, si no es numero lanza la excepcion
    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText().trim();

        if (texto.isEmpty()) {
            throw new ValidacionException("El campo " + nombreCampo + " es obligatorio.");
        }

        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + nombreCampo + " debe ser un número entero.");
        }
    }

    // RF1: registrar una coleccion en el mismo momento
    private void crearColeccion() {

        try {
            Coleccion nueva = new Coleccion(0,
                    txtNuevaNombre.getText(),
                    txtNuevaDescripcion.getText(),
                    cmbNuevaCategoria.getValue());

            int id = coleccionDAO.guardar(nueva);
            nueva.setIdColeccion(id);

            cargarColecciones();

            // dejar seleccionada la coleccion nueva
            for (Coleccion c : cmbColeccion.getItems()) {
                if (c.getIdColeccion() == id) {
                    cmbColeccion.setValue(c);
                }
            }

            txtNuevaNombre.clear();
            txtNuevaDescripcion.clear();
            cmbNuevaCategoria.setValue(null);

        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    // metodo guardar (sirve para registrar y para editar)
    private void guardarCancion() {

        try {
            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new ValidacionException("Debe seleccionar el tipo de canción.");
            }

            int codigo = leerEntero(txtCodigo, "código");
            String titulo = txtTitulo.getText();
            int anio = leerEntero(txtAnio, "año de publicación");
            int duracion = leerEntero(txtDuracion, "duración (segundos)");

            if (cmbPuntuacion.getValue() == null) {
                throw new ValidacionException("Debe seleccionar la puntuación personal.");
            }
            int puntuacion = cmbPuntuacion.getValue();

            String favorito = cmbFavorito.getValue();
            String estado = cmbEstado.getValue();
            Coleccion coleccion = cmbColeccion.getValue();

            // crear el objeto segun el tipo (las validaciones estan en el modelo)
            Cancion cancion;
            if (tipo.equals("Original")) {
                int bpm = leerEntero(txtBpm, "BPM");
                cancion = new CancionOriginal(codigo, titulo, anio, duracion, puntuacion,
                        favorito, estado, coleccion, bpm, cmbPlataforma.getValue());
            } else {
                cancion = new CoverRemix(codigo, titulo, anio, duracion, puntuacion,
                        favorito, estado, coleccion, txtCreador.getText(), cmbTipoVersion.getValue());
            }

            // reglas de negocio R2 y R3
            validarLimites(cancion);

            if (modoEdicion) {
                dao.modificar(cancion);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Canción modificada exitosamente.");
            } else {
                if (dao.existe(codigo)) {
                    throw new ValidacionException("Ya existe una canción con el código " + codigo + ".");
                }
                dao.guardar(cancion);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Canción guardada exitosamente.");
            }

            cerrarVentana();

        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    // R2: maximo 20 canciones por coleccion
    // R3: maximo 30 canciones por tipo sin contar las archivadas
    private void validarLimites(Cancion nueva) {

        // R2: solo se revisa si es nueva o si cambio de coleccion
        boolean cambiaColeccion = !modoEdicion
                || cancionOriginal.getColeccion().getIdColeccion() != nueva.getColeccion().getIdColeccion();

        if (cambiaColeccion) {
            int cantidad = dao.contarPorColeccion(nueva.getColeccion().getIdColeccion());
            if (cantidad >= MAX_POR_COLECCION) {
                throw new ValidacionException("La colección \"" + nueva.getColeccion().getNombre()
                        + "\" ya tiene el máximo de " + MAX_POR_COLECCION + " canciones.");
            }
        }

        // R3: solo se revisa si la cancion pasa a ocupar un cupo
        boolean ocupaCupo = !nueva.getEstado().equals("Archivada");
        boolean yaOcupabaCupo = modoEdicion && !cancionOriginal.getEstado().equals("Archivada");

        if (ocupaCupo && !yaOcupabaCupo) {
            int cantidad = dao.contarActivasPorTipo(nueva.getTipo());
            if (cantidad >= MAX_POR_TIPO) {
                throw new ValidacionException("Ya se alcanzó la capacidad máxima de " + MAX_POR_TIPO
                        + " canciones activas de tipo " + nueva.getTipo() + ".");
            }
        }
    }
}
