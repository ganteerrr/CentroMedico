package com.example.centromedico.controller;

import com.example.centromedico.App;
import com.example.centromedico.exception.PersistenciaException;
import com.example.centromedico.model.AtencionMedica;
import com.example.centromedico.repository.CentroMedicoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    private CentroMedicoRepository repository;
    private final ObservableList<AtencionMedica> atenciones = FXCollections.observableArrayList();
    private FilteredList<AtencionMedica> filtradas;

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<AtencionMedica> tabla;
    @FXML
    private TableColumn<AtencionMedica, String> colCodigo;
    @FXML
    private TableColumn<AtencionMedica, String> colRut;
    @FXML
    private TableColumn<AtencionMedica, String> colPaciente;
    @FXML
    private TableColumn<AtencionMedica, String> colTipo;
    @FXML
    private TableColumn<AtencionMedica, Integer> colDuracion;
    @FXML
    private TableColumn<AtencionMedica, String> colEstado;
    @FXML
    private TableColumn<AtencionMedica, String> colCosto;
    @FXML
    private Label lblMensaje;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaciente().getRut()));
        colPaciente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaciente().getNombreCompleto()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDuracion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDuracionMinutos()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatearCosto(c.getValue().calcularCosto())));
        tabla.setPlaceholder(new Label("No hay atenciones para mostrar."));

        filtradas = new FilteredList<>(atenciones, a -> true);
        tabla.setItems(filtradas);
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> filtrar(texto));
    }

    public void iniciar(CentroMedicoRepository repository) {
        this.repository = repository;
        cargarTabla();
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        AtencionMedica seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una atención de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onAvanzarEstado() {
        AtencionMedica seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una atención de la tabla para avanzar su estado.");
            return;
        }

        String estadoAnterior = seleccionada.getEstado();
        if (!seleccionada.avanzarEstado()) {
            mostrarError("No se puede avanzar: la atención ya está en el estado " + estadoAnterior + ".");
            return;
        }

        try {
            repository.actualizarAtencion(seleccionada);
            cargarTabla();
            mostrarExito("Atención " + seleccionada.getCodigo() + ": " + estadoAnterior
                    + " → " + seleccionada.getEstado() + ".");
        } catch (PersistenciaException e) {
            cargarTabla();
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        AtencionMedica seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una atención de la tabla para eliminar.");
            return;
        }

        ButtonType eliminar = new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres eliminar la atención " + seleccionada.getCodigo() + "?", eliminar, cancelar);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);
        alerta.getDialogPane().getStylesheets().add(App.estilos());

        if (alerta.showAndWait().orElse(cancelar) != eliminar) {
            return;
        }

        try {
            repository.eliminarAtencion(seleccionada.getCodigo());
            cargarTabla();
            mostrarExito("Atención " + seleccionada.getCodigo() + " eliminada.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(AtencionMedica atencion) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("formulario-view.fxml"));
            Scene escena = new Scene(loader.load());
            escena.getStylesheets().add(App.estilos());

            FormularioController formulario = loader.getController();
            formulario.iniciar(repository, atencion);

            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setTitle(atencion == null ? "Nueva atención" : "Editar atención");
            ventana.setScene(escena);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                cargarTabla();
                mostrarExito(formulario.getMensaje());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario.");
        }
    }

    private void cargarTabla() {
        try {
            atenciones.setAll(repository.listarAtenciones());
        } catch (PersistenciaException e) {
            atenciones.clear();
            mostrarError(e.getMessage());
        }
    }

    private void filtrar(String texto) {
        String buscado = texto.trim().toLowerCase();
        filtradas.setPredicate(a -> buscado.isEmpty() || coincide(a, buscado));
    }

    private boolean coincide(AtencionMedica a, String buscado) {
        return contiene(a.getCodigo(), buscado)
                || contiene(a.getPaciente().getRut(), buscado)
                || contiene(a.getPaciente().getNombreCompleto(), buscado)
                || contiene(a.getTipo(), buscado)
                || contiene(a.getEstado(), buscado);
    }

    private boolean contiene(String texto, String buscado) {
        return texto != null && texto.toLowerCase().contains(buscado);
    }

    private String formatearCosto(double costo) {
        return String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", "mensaje-exito");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.getStyleClass().setAll("label", "mensaje", "mensaje-error");
        lblMensaje.setText(mensaje);
    }
}
