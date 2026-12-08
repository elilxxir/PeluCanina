package cl.pelucanina.controller;

import cl.pelucanina.exception.PersistenciaException;
import cl.pelucanina.exception.ValidacionException;
import cl.pelucanina.model.Duenio;
import cl.pelucanina.model.Perro;
import cl.pelucanina.model.PerroPeloCorto;
import cl.pelucanina.model.PerroPeloLargo;
import cl.pelucanina.model.PerroPeloRizado;
import cl.pelucanina.repository.PerroRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class FormularioController {

    private static final String TIPO_CORTO = "Pelo corto";
    private static final String TIPO_LARGO = "Pelo largo";
    private static final String TIPO_RIZADO = "Pelo rizado";

    @FXML
    private Label lblTitulo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtRaza;
    @FXML
    private TextField txtEdad;
    @FXML
    private TextField txtPeso;
    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private HBox paneCorto;
    @FXML
    private TextField txtNivelMuda;
    @FXML
    private CheckBox chkAntipulgas;

    @FXML
    private HBox paneLargo;
    @FXML
    private TextField txtLargoPelo;
    @FXML
    private CheckBox chkNudos;

    @FXML
    private HBox paneRizado;
    @FXML
    private TextField txtDensidad;
    @FXML
    private ComboBox<String> cmbEstilo;

    @FXML
    private ComboBox<Duenio> cmbDuenio;
    @FXML
    private TextField txtDuenioNombre;
    @FXML
    private TextField txtDuenioTelefono;
    @FXML
    private TextField txtDuenioComuna;

    private PerroRepository repositorio;
    private boolean editando = false;
    private boolean guardado = false;
    private Duenio duenioExistente = null;

    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(TIPO_CORTO, TIPO_LARGO, TIPO_RIZADO);
        cmbEstado.getItems().addAll(Perro.ESTADOS);
        cmbEstilo.getItems().addAll(PerroPeloRizado.ESTILOS);

        // Al elegir el tipo solo quedan habilitados los datos propios de ese tipo
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarTipo());
        actualizarTipo();

        // Al elegir un dueño ya registrado se cargan sus datos y se bloquean los campos
        cmbDuenio.valueProperty().addListener((obs, anterior, nuevo) -> {
            if (editando) {
                return;
            }
            duenioExistente = nuevo;
            if (nuevo != null) {
                txtDuenioNombre.setText(nuevo.getNombreCompleto());
                txtDuenioTelefono.setText(nuevo.getTelefono());
                txtDuenioComuna.setText(nuevo.getComuna());
                bloquearDuenio(true);
            } else {
                txtDuenioNombre.clear();
                txtDuenioTelefono.clear();
                txtDuenioComuna.clear();
                bloquearDuenio(false);
            }
        });
    }

    // Recibe el repositorio y, si es una edición, el perro que se va a modificar
    public void setDatos(PerroRepository repositorio, Perro perro) {
        this.repositorio = repositorio;
        try {
            cmbDuenio.setItems(FXCollections.observableArrayList(repositorio.listarDuenios()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }

        if (perro == null) {
            // Ficha nueva: siempre se registra en el primer estado
            cmbEstado.setValue(Perro.ESTADOS[0]);
            cmbEstado.setDisable(true);
        } else {
            cargarPerro(perro);
        }
    }

    private void cargarPerro(Perro perro) {
        editando = true;
        lblTitulo.setText("Editar ficha " + perro.getCodigoFicha());

        txtCodigo.setText(perro.getCodigoFicha());
        txtCodigo.setEditable(false); // el código no se puede modificar
        cmbTipo.setValue(perro.getTipo());
        cmbTipo.setDisable(true);
        txtNombre.setText(perro.getNombre());
        txtRaza.setText(perro.getRaza());
        txtEdad.setText(String.valueOf(perro.getEdad()));
        txtPeso.setText(String.valueOf(perro.getPeso()));
        cmbEstado.setValue(perro.getEstado());

        if (perro instanceof PerroPeloCorto) {
            PerroPeloCorto corto = (PerroPeloCorto) perro;
            txtNivelMuda.setText(String.valueOf(corto.getNivelMuda()));
            chkAntipulgas.setSelected(corto.isAntipulgas());
        } else if (perro instanceof PerroPeloLargo) {
            PerroPeloLargo largo = (PerroPeloLargo) perro;
            txtLargoPelo.setText(String.valueOf(largo.getLargoPelo()));
            chkNudos.setSelected(largo.isNudos());
        } else if (perro instanceof PerroPeloRizado) {
            PerroPeloRizado rizado = (PerroPeloRizado) perro;
            txtDensidad.setText(String.valueOf(rizado.getDensidadPelo()));
            cmbEstilo.setValue(rizado.getEstiloCorte());
        }

        // En la edición el dueño se muestra pero no se modifica
        duenioExistente = perro.getDuenio();
        txtDuenioNombre.setText(duenioExistente.getNombreCompleto());
        txtDuenioTelefono.setText(duenioExistente.getTelefono());
        txtDuenioComuna.setText(duenioExistente.getComuna());
        bloquearDuenio(true);
        cmbDuenio.setDisable(true);
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void actualizarTipo() {
        String tipo = cmbTipo.getValue();
        paneCorto.setDisable(!TIPO_CORTO.equals(tipo));
        paneLargo.setDisable(!TIPO_LARGO.equals(tipo));
        paneRizado.setDisable(!TIPO_RIZADO.equals(tipo));
    }

    private void bloquearDuenio(boolean bloquear) {
        txtDuenioNombre.setDisable(bloquear);
        txtDuenioTelefono.setDisable(bloquear);
        txtDuenioComuna.setDisable(bloquear);
    }

    @FXML
    private void nuevoDuenio() {
        if (editando) {
            return;
        }
        cmbDuenio.getSelectionModel().clearSelection();
        duenioExistente = null;
        txtDuenioNombre.clear();
        txtDuenioTelefono.clear();
        txtDuenioComuna.clear();
        bloquearDuenio(false);
    }

    @FXML
    private void guardar() {
        try {
            Perro perro = construirPerro();
            if (editando) {
                repositorio.actualizar(perro);
            } else {
                repositorio.registrar(perro);
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Revise los datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    // Lee el formulario y crea el objeto del subtipo elegido (el modelo valida los datos)
    private Perro construirPerro() throws ValidacionException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Debe seleccionar el tipo de perro.");
        }
        String codigo = txtCodigo.getText().trim();
        String nombre = txtNombre.getText();
        String raza = txtRaza.getText();
        int edad = leerEntero(txtEdad, "La edad");
        double peso = leerDecimal(txtPeso, "El peso");
        String estado = cmbEstado.getValue();
        Duenio duenio = obtenerDuenio();

        switch (tipo) {
            case TIPO_CORTO:
                return new PerroPeloCorto(codigo, nombre, raza, edad, peso, estado, duenio,
                        leerEntero(txtNivelMuda, "El nivel de muda"), chkAntipulgas.isSelected());
            case TIPO_LARGO:
                return new PerroPeloLargo(codigo, nombre, raza, edad, peso, estado, duenio,
                        leerEntero(txtLargoPelo, "El largo del pelo"), chkNudos.isSelected());
            default:
                return new PerroPeloRizado(codigo, nombre, raza, edad, peso, estado, duenio,
                        leerEntero(txtDensidad, "La densidad del pelo"), cmbEstilo.getValue());
        }
    }

    private Duenio obtenerDuenio() throws ValidacionException {
        if (duenioExistente != null) {
            return duenioExistente;
        }
        return new Duenio(txtDuenioNombre.getText().trim(), txtDuenioTelefono.getText().trim(),
                txtDuenioComuna.getText());
    }

    private int leerEntero(TextField campo, String nombreCampo) throws ValidacionException {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new ValidacionException(nombreCampo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombreCampo + " debe ser un número entero.");
        }
    }

    private double leerDecimal(TextField campo, String nombreCampo) throws ValidacionException {
        String texto = campo.getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            throw new ValidacionException(nombreCampo + " es obligatorio.");
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new ValidacionException(nombreCampo + " debe ser un número (por ejemplo 12,5).");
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
