package com.example.centromedico.controller;

import com.example.centromedico.App;
import com.example.centromedico.exception.PersistenciaException;
import com.example.centromedico.exception.ValidacionException;
import com.example.centromedico.model.AtencionMedica;
import com.example.centromedico.model.ConsultaMedica;
import com.example.centromedico.model.Paciente;
import com.example.centromedico.model.ProcedimientoMedico;
import com.example.centromedico.repository.CentroMedicoRepository;
import com.example.centromedico.util.Validador;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class FormularioController {

    private CentroMedicoRepository repository;
    private AtencionMedica enEdicion;
    private boolean guardado = false;
    private String mensaje = "";

    @FXML
    private TextField txtCodigo;
    @FXML
    private ComboBox<Paciente> cmbPaciente;
    @FXML
    private ComboBox<String> cmbTipoAtencion;
    @FXML
    private TextField txtDuracion;
    @FXML
    private TextField txtCostoBase;
    @FXML
    private ComboBox<String> cmbEspecialidad;
    @FXML
    private ComboBox<String> cmbTipoProcedimiento;
    @FXML
    private Label lblMensaje;

    @FXML
    private void initialize() {
        cmbTipoAtencion.setItems(FXCollections.observableArrayList(
                AtencionMedica.TIPO_CONSULTA, AtencionMedica.TIPO_PROCEDIMIENTO));
        cmbTipoAtencion.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cmbEspecialidad.setItems(FXCollections.observableArrayList(ConsultaMedica.ESPECIALIDADES));
        cmbTipoProcedimiento.setItems(FXCollections.observableArrayList(ProcedimientoMedico.TIPOS));

        cmbPaciente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Paciente paciente) {
                return paciente == null ? "" : paciente.getRut() + " - " + paciente.getNombreCompleto();
            }

            @Override
            public Paciente fromString(String texto) {
                return null;
            }
        });

        actualizarCamposPorTipo();
    }

    public void iniciar(CentroMedicoRepository repository, AtencionMedica atencion) {
        this.repository = repository;
        this.enEdicion = atencion;
        try {
            cmbPaciente.setItems(FXCollections.observableArrayList(repository.listarPacientes()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        if (atencion != null) {
            cargarAtencion(atencion);
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensaje() {
        return mensaje;
    }

    @FXML
    private void onGuardar() {
        try {
            AtencionMedica atencion = crearDesdeFormulario();
            if (enEdicion == null) {
                repository.registrarAtencion(atencion);
            } else {
                repository.actualizarAtencion(atencion);
            }
            guardado = true;
            mensaje = "Atención " + atencion.getCodigo() + (enEdicion == null ? " registrada." : " actualizada.");
            cerrar();
        } catch (ValidacionException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    @FXML
    private void onNuevoPaciente() {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Nuevo paciente");
        dialogo.setHeaderText("Registrar paciente nuevo");
        dialogo.getDialogPane().getStylesheets().add(App.estilos());

        ButtonType guardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogo.getDialogPane().getButtonTypes().addAll(guardar, cancelar);

        TextField rut = new TextField();
        TextField nombre = new TextField();
        TextField telefono = new TextField();
        Label error = new Label();
        error.getStyleClass().add("texto-error");
        rut.setPromptText("12345678-9");
        telefono.setPromptText("+56912345678");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("RUT"), rut);
        grid.addRow(1, new Label("Nombre completo"), nombre);
        grid.addRow(2, new Label("Teléfono"), telefono);
        grid.add(error, 0, 3, 2, 1);
        dialogo.getDialogPane().setContent(grid);

        Node botonGuardar = dialogo.getDialogPane().lookupButton(guardar);
        botonGuardar.addEventFilter(ActionEvent.ACTION, evento -> {
            try {
                Paciente nuevo = new Paciente(
                        Validador.validarRut(rut.getText()),
                        Validador.validarNombre(nombre.getText()),
                        Validador.validarTelefono(telefono.getText()));
                repository.registrarPaciente(nuevo);
                cmbPaciente.getItems().add(nuevo);
                cmbPaciente.setValue(nuevo);
            } catch (ValidacionException | PersistenciaException e) {
                error.setText(e.getMessage());
                evento.consume();
            }
        });

        dialogo.showAndWait();
    }

    private AtencionMedica crearDesdeFormulario() throws ValidacionException, PersistenciaException {
        String codigo = Validador.validarCodigo(txtCodigo.getText());
        if (enEdicion == null && repository.existeCodigo(codigo)) {
            throw new ValidacionException("Código: ya existe una atención con ese código.");
        }

        Paciente paciente = cmbPaciente.getValue();
        if (paciente == null) {
            throw new ValidacionException("Paciente: seleccione uno de la lista o cree uno nuevo.");
        }

        String tipo = cmbTipoAtencion.getValue();
        if (tipo == null) {
            throw new ValidacionException("Tipo: seleccione una opción.");
        }

        int duracion = Validador.validarDuracion(txtDuracion.getText());
        double costoBase = Validador.validarCosto(txtCostoBase.getText());
        String estado = enEdicion == null ? AtencionMedica.ESTADO_INICIAL : enEdicion.getEstado();

        AtencionMedica atencion;
        if (AtencionMedica.TIPO_CONSULTA.equals(tipo)) {
            String especialidad = Validador.validarSeleccion(
                    cmbEspecialidad.getValue(), ConsultaMedica.ESPECIALIDADES, "Especialidad");
            atencion = new ConsultaMedica(codigo, duracion, estado, especialidad, costoBase);
        } else {
            String tipoProcedimiento = Validador.validarSeleccion(
                    cmbTipoProcedimiento.getValue(), ProcedimientoMedico.TIPOS, "Tipo de procedimiento");
            atencion = new ProcedimientoMedico(codigo, duracion, estado, tipoProcedimiento, costoBase);
        }

        atencion.setPaciente(paciente);
        return atencion;
    }

    private void cargarAtencion(AtencionMedica atencion) {
        txtCodigo.setText(atencion.getCodigo());
        txtCodigo.setDisable(true);

        for (Paciente paciente : cmbPaciente.getItems()) {
            if (paciente.getRut().equals(atencion.getPaciente().getRut())) {
                cmbPaciente.setValue(paciente);
            }
        }

        cmbTipoAtencion.setValue(atencion.getTipo());
        cmbTipoAtencion.setDisable(true);
        txtDuracion.setText(String.valueOf(atencion.getDuracionMinutos()));
        txtCostoBase.setText(String.valueOf(atencion.getCostoBase()));

        if (atencion instanceof ConsultaMedica consulta) {
            cmbEspecialidad.setValue(consulta.getEspecialidad());
        } else if (atencion instanceof ProcedimientoMedico procedimiento) {
            cmbTipoProcedimiento.setValue(procedimiento.getTipoProcedimiento());
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipoAtencion.getValue();
        cmbEspecialidad.setDisable(!AtencionMedica.TIPO_CONSULTA.equals(tipo));
        cmbTipoProcedimiento.setDisable(!AtencionMedica.TIPO_PROCEDIMIENTO.equals(tipo));
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void mostrarError(String texto) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", "mensaje-error");
        lblMensaje.setText(texto);
    }
}
