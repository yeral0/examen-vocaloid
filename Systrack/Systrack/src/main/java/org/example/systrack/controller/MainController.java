package org.example.systrack.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.systrack.dao.CancionDAO;
import org.example.systrack.model.Cancion;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnNuevo, btnEditar, btnEliminar;

    @FXML
    private TableView<Cancion> tblCanciones;

    @FXML
    private TableColumn<Cancion, Integer> colCodigo, colPuntaje;

    @FXML
    private TableColumn<Cancion, String> colTitulo, colTipo, colColeccion, colEstado;

    // OBJETO DEL DAO
    private CancionDAO dao = new CancionDAO();

    // todas las canciones que hay en la bbdd
    private List<Cancion> todas = new ArrayList<>();

    public void initialize() {

        // Configurar las columnas de la tabla
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colColeccion.setCellValueFactory(new PropertyValueFactory<>("nombreColeccion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colPuntaje.setCellValueFactory(new PropertyValueFactory<>("puntaje"));

        // cargar la tabla
        listarCanciones();

        // busqueda en tiempo real (RF3): cada vez que cambia el texto se filtra
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar());

        // Asignar funcion a los botones
        btnNuevo.setOnAction(e -> abrirFormulario(null));
        btnEditar.setOnAction(e -> editarCancion());
        btnEliminar.setOnAction(e -> eliminarCancion());
    }

    // metodo para generar una alerta general
    public void mostrarAlerta(Alert.AlertType tipo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle("Systrack");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // trae las canciones desde la bbdd y las muestra
    public void listarCanciones() {
        try {
            todas = dao.listar();
            filtrar();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error: " + e.getMessage());
        }
    }

    // muestra solo las canciones que coinciden con el texto de busqueda
    // (por codigo o por el nombre de la coleccion)
    private void filtrar() {

        String texto = txtBuscar.getText().trim().toLowerCase();
        ObservableList<Cancion> lista = FXCollections.observableArrayList();

        for (Cancion c : todas) {
            boolean coincide = texto.isEmpty()
                    || String.valueOf(c.getCodigo()).contains(texto)
                    || c.getNombreColeccion().toLowerCase().contains(texto);

            if (coincide) {
                lista.add(c);
            }
        }

        tblCanciones.setItems(lista);
    }

    // abre el formulario en una ventana secundaria
    // si cancion es null es para registrar, si no es para editar
    private void abrirFormulario(Cancion cancion) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/systrack/view/cancion-form-view.fxml"));

            Parent root = loader.load();

            // si estamos editando, cargamos los datos en el formulario
            if (cancion != null) {
                CancionFormController form = loader.getController();
                form.cargarCancion(cancion);
            }

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/org/example/systrack/css/style.css").toExternalForm());

            Stage ventana = new Stage();
            ventana.setTitle(cancion == null ? "Registrar canción" : "Editar canción");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(scene);
            ventana.showAndWait();

            // al cerrar el formulario se actualiza la tabla (RF4)
            listarCanciones();

        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    // metodo editar
    private void editarCancion() {

        Cancion seleccionada = tblCanciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Debe seleccionar una canción de la tabla.");
            return;
        }

        abrirFormulario(seleccionada);
    }

    // metodo eliminar (RF5) con confirmacion
    private void eliminarCancion() {

        Cancion seleccionada = tblCanciones.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Debe seleccionar una canción de la tabla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Systrack");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que desea eliminar la canción \""
                + seleccionada.getTitulo() + "\"?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                dao.eliminar(seleccionada.getCodigo());
                listarCanciones();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Canción eliminada exitosamente.");
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error: " + e.getMessage());
            }
        }
    }
}
