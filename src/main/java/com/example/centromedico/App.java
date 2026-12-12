package com.example.centromedico;

import com.example.centromedico.controller.MainController;
import com.example.centromedico.dao.CentroMedicoDaoImpl;
import com.example.centromedico.repository.CentroMedicoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        CentroMedicoRepository repository = new CentroMedicoRepository(new CentroMedicoDaoImpl());

        FXMLLoader loader = new FXMLLoader(App.class.getResource("hello-view.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(estilos());

        MainController controlador = loader.getController();
        controlador.iniciar(repository);

        stage.setTitle("Centro Médico — Gestión de Atenciones");
        stage.setScene(scene);
        stage.show();
    }

    public static String estilos() {
        return App.class.getResource("styles.css").toExternalForm();
    }
}
