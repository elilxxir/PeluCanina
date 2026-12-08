package cl.pelucanina.controller;

import cl.pelucanina.exception.PersistenciaException;
import cl.pelucanina.model.Perro;
import cl.pelucanina.repository.PerroRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class PrincipalController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Perro> tabla;
    @FXML
    private TableColumn<Perro, String> colCodigo;
    @FXML
    private TableColumn<Perro, String> colTipo;
    @FXML
    private TableColumn<Perro, String> colNombre;
    @FXML
    private TableColumn<Perro, String> colDuenio;
    @FXML
    private TableColumn<Perro, String> colEstado;
    @FXML
    private TableColumn<Perro, String> colAtencion;
    @FXML
    private TableColumn<Perro, String> colCosto;

    private PerroRepository repositorio;
    private final ObservableList<Perro> perros = FXCollections.observableArrayList();
    private FilteredList<Perro> perrosFiltrados;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoFicha()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colDuenio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDuenio().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colAtencion.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().requiereAtencionEspecial() ? "Sí" : "No"));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularCosto())));

        // La tabla muestra una lista filtrada sobre la colección observable
        perrosFiltrados = new FilteredList<>(perros, p -> true);
        tabla.setItems(perrosFiltrados);

        // Filtro en tiempo real: se actualiza con cada letra escrita
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar(nuevo));

        // Cada fila toma el estilo de su estado
        tabla.setRowFactory(tv -> new TableRow<Perro>() {
            @Override
            protected void updateItem(Perro perro, boolean vacio) {
                super.updateItem(perro, vacio);
                getStyleClass().removeAll("fila-agendado", "fila-peluqueria", "fila-listo", "fila-retirado");
                if (!vacio && perro != null) {
                    String clase = claseEstado(perro.getEstado());
                    if (!clase.isEmpty()) {
                        getStyleClass().add(clase);
                    }
                }
            }
        });
    }

    // El controlador recibe el repositorio desde App: no conoce los DAO
    public void setRepositorio(PerroRepository repositorio) {
        this.repositorio = repositorio;
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            perros.setAll(repositorio.listar());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    private void filtrar(String texto) {
        String criterio = (texto == null) ? "" : texto.trim().toLowerCase();
        perrosFiltrados.setPredicate(perro -> criterio.isEmpty()
                || perro.getCodigoFicha().toLowerCase().contains(criterio)
                || perro.getDuenio().getNombreCompleto().toLowerCase().contains(criterio)
                || perro.getDuenio().getTelefono().contains(criterio));
    }

    private String claseEstado(String estado) {
        switch (estado) {
            case "Agendado":
                return "fila-agendado";
            case "En peluquería":
                return "fila-peluqueria";
            case "Listo":
                return "fila-listo";
            case "Retirado":
                return "fila-retirado";
            default:
                return "";
        }
    }

    @FXML
    private void nuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void editar() {
        Perro seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Editar ficha", "Seleccione una ficha de la tabla.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void eliminar() {
        Perro seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminar ficha", "Seleccione una ficha de la tabla.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar ficha");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que desea eliminar la ficha " + seleccionado.getCodigoFicha()
                + " de " + seleccionado.getNombre() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionado.getCodigoFicha());
                cargarDatos();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
            }
        }
    }

    // Abre la vista secundaria; si es una edición se le entrega el perro seleccionado
    private void abrirFormulario(Perro perro) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/cl/pelucanina/view/formulario.fxml"));
            Parent raiz = cargador.load();
            FormularioController controlador = cargador.getController();
            controlador.setDatos(repositorio, perro);

            Stage ventana = new Stage();
            ventana.setTitle(perro == null ? "Nueva ficha" : "Editar ficha " + perro.getCodigoFicha());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
